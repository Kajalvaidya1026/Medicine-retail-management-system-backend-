
package com.deesha.medicine_distribution.serviceImpl;

import com.deesha.medicine_distribution.service.PurchaseOrderService;
import com.deesha.medicine_distribution.dto.PurchaseOrderRequest;
import com.deesha.medicine_distribution.dto.PurchaseOrderResponse;

import com.deesha.medicine_distribution.model.PurchaseOrderMaster;
import com.deesha.medicine_distribution.model.PurchaseOrderDetail;
import com.deesha.medicine_distribution.model.PurchaseOrderTC;

import com.deesha.medicine_distribution.repository.PurchaseOrderMasterRepository;
import com.deesha.medicine_distribution.repository.PurchaseOrderDetailRepository;
import com.deesha.medicine_distribution.repository.PurchaseOrderTCRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    // Repository dependencies
    private final PurchaseOrderMasterRepository masterRepository;
    private final PurchaseOrderDetailRepository detailRepository;
    private final PurchaseOrderTCRepository tcRepository;

    // JPA EntityManager for refreshing database-generated values
    @PersistenceContext
    private EntityManager entityManager;

    // Constructor injection
    public PurchaseOrderServiceImpl(
            PurchaseOrderMasterRepository masterRepository,
            PurchaseOrderDetailRepository detailRepository,
            PurchaseOrderTCRepository tcRepository) {

        this.masterRepository = masterRepository;
        this.detailRepository = detailRepository;
        this.tcRepository = tcRepository;
    }

    // SAVE PURCHASE ORDER
    @Override
    public PurchaseOrderResponse savePurchaseOrder(
            PurchaseOrderRequest request) {

        // 1. Validate incoming request
        validateRequest(request);

        // 2. Create and populate Purchase Order master
        PurchaseOrderMaster master = new PurchaseOrderMaster();

        setMasterFields(master, request);

        master.setPoStatus("Draft");
        master.setIsActive(true);
        master.setIsDeleted(false);
        master.setCreatedBy(request.getCreatedBy());

        // 3. Save Purchase Order master
        PurchaseOrderMaster savedMaster =
                masterRepository.save(master);

        // 4. Flush pending changes to the database
        entityManager.flush();

        // 5. Refresh entity to retrieve database-generated values
        entityManager.refresh(savedMaster);

        // 6. Save medicine details
        saveDetails(savedMaster.getPoId(), request);

        // 7. Save Terms and Conditions
        saveTerms(savedMaster.getPoId(), request);

        // 8. Build and return complete response
        return buildResponse(savedMaster);
    }

    // GET PURCHASE ORDER BY ID
    @Override
    @Transactional(readOnly = true)
    public PurchaseOrderResponse getPurchaseOrderById(Long poId) {

        PurchaseOrderMaster master = getActiveMaster(poId);

        return buildResponse(master);
    }

    // GET ALL PURCHASE ORDERS
    @Override
    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> getAllPurchaseOrders() {

        List<PurchaseOrderResponse> responses = new ArrayList<>();

        List<PurchaseOrderMaster> masters =
                masterRepository.findAll();

        for (PurchaseOrderMaster master : masters) {

            if (!Boolean.TRUE.equals(master.getIsDeleted())
                    && Boolean.TRUE.equals(master.getIsActive())) {

                responses.add(buildResponse(master));
            }
        }

        return responses;
    }

    // UPDATE PURCHASE ORDER
    @Override
    public PurchaseOrderResponse updatePurchaseOrder(
            Long poId,
            PurchaseOrderRequest request) {

        validateRequest(request);

        PurchaseOrderMaster master = getActiveMaster(poId);

        setMasterFields(master, request);

        master.setUpdatedBy(request.getCreatedBy());
        master.setUpdatedDate(LocalDateTime.now());

        PurchaseOrderMaster updatedMaster =
                masterRepository.save(master);

        // Deactivate old medicine details
        List<PurchaseOrderDetail> oldDetails =
                detailRepository.findByPoId(poId);

        for (PurchaseOrderDetail detail : oldDetails) {
            detail.setIsActive(false);
            detail.setIsDeleted(true);
        }

        detailRepository.saveAll(oldDetails);

        // Save updated medicine details
        saveDetails(poId, request);

        // Replace existing Terms and Conditions
        List<PurchaseOrderTC> oldTerms =
                tcRepository.findByPoId(poId);

        tcRepository.deleteAll(oldTerms);

        saveTerms(poId, request);

        return buildResponse(updatedMaster);
    }

    // DELETE PURCHASE ORDER
    @Override
    public void deletePurchaseOrder(Long poId) {

        PurchaseOrderMaster master = getActiveMaster(poId);

        // Soft delete master record
        master.setIsActive(false);
        master.setIsDeleted(true);
        master.setDeletedDate(LocalDateTime.now());

        masterRepository.save(master);

        // Soft delete medicine details
        List<PurchaseOrderDetail> details =
                detailRepository.findByPoId(poId);

        for (PurchaseOrderDetail detail : details) {
            detail.setIsActive(false);
            detail.setIsDeleted(true);
        }

        detailRepository.saveAll(details);

        // Delete Terms and Conditions
        List<PurchaseOrderTC> terms =
                tcRepository.findByPoId(poId);

        tcRepository.deleteAll(terms);
    }

    // SET PURCHASE ORDER MASTER FIELDS AND CALCULATE TOTALS
    private void setMasterFields(
            PurchaseOrderMaster master,
            PurchaseOrderRequest request) {

        master.setPoNo(request.getPoNo().trim());
        master.setPoDate(request.getPoDate());
        master.setSupplierId(request.getSupplierId());
        master.setSupplierName(request.getSupplierName());
        master.setPoRemarks(request.getPoRemarks());

        BigDecimal gross = BigDecimal.ZERO;
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;

        for (PurchaseOrderRequest.PurchaseOrderDetailRequest item
                : request.getDetails()) {

            BigDecimal qty = value(item.getQty());
            BigDecimal rate = value(item.getRate());

            BigDecimal lineGross = qty.multiply(rate)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal discountPercent =
                    value(item.getDiscountPercent());

            BigDecimal lineDiscount;

            if (discountPercent.compareTo(BigDecimal.ZERO) > 0) {

                lineDiscount = lineGross
                        .multiply(discountPercent)
                        .divide(
                                new BigDecimal("100"),
                                2,
                                RoundingMode.HALF_UP
                        );

            } else {

                lineDiscount = value(item.getDiscountAmount())
                        .setScale(2, RoundingMode.HALF_UP);
            }

            BigDecimal taxable = lineGross.subtract(lineDiscount);

            BigDecimal gst = value(item.getGstPercent());

            BigDecimal lineTax = taxable
                    .multiply(gst)
                    .divide(
                            new BigDecimal("100"),
                            2,
                            RoundingMode.HALF_UP
                    );

            gross = gross.add(lineGross);
            discount = discount.add(lineDiscount);
            tax = tax.add(lineTax);
        }

        BigDecimal roundOff = value(request.getPoRoundOff());

        BigDecimal total = gross
                .subtract(discount)
                .add(tax)
                .add(roundOff);

        master.setPoGrossAmount(gross);
        master.setPoDiscountAmount(discount);
        master.setPoTaxAmount(tax);
        master.setPoRoundOff(roundOff);
        master.setPoTotalAmount(total);
    }

    // SAVE PURCHASE ORDER MEDICINE DETAILS
    private void saveDetails(
            Long poId,
            PurchaseOrderRequest request) {

        List<PurchaseOrderDetail> details = new ArrayList<>();

        for (PurchaseOrderRequest.PurchaseOrderDetailRequest item
                : request.getDetails()) {

            BigDecimal qty = value(item.getQty());
            BigDecimal freeQty = value(item.getFreeQty());
            BigDecimal rate = value(item.getRate());

            BigDecimal gross = qty.multiply(rate)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal discountPercent =
                    value(item.getDiscountPercent());

            BigDecimal discount;

            if (discountPercent.compareTo(BigDecimal.ZERO) > 0) {

                discount = gross.multiply(discountPercent)
                        .divide(
                                new BigDecimal("100"),
                                2,
                                RoundingMode.HALF_UP
                        );

            } else {

                discount = value(item.getDiscountAmount())
                        .setScale(2, RoundingMode.HALF_UP);
            }

            BigDecimal taxable = gross.subtract(discount);

            BigDecimal gstPercent = value(item.getGstPercent());

            BigDecimal tax = taxable.multiply(gstPercent)
                    .divide(
                            new BigDecimal("100"),
                            2,
                            RoundingMode.HALF_UP
                    );

            BigDecimal amount = taxable.add(tax);

            PurchaseOrderDetail detail =
                    new PurchaseOrderDetail();

            detail.setPoId(poId);
            detail.setProductId(item.getProductId());
            detail.setProductName(item.getProductName());

            detail.setQty(qty);
            detail.setFreeQty(freeQty);
            detail.setRate(rate);

            detail.setDiscountPercent(discountPercent);
            detail.setDiscountAmount(discount);

            detail.setGrossAmount(gross);
            detail.setTaxableAmount(taxable);

            detail.setGstPercent(gstPercent);
            detail.setTaxAmount(tax);
            detail.setAmount(amount);

            detail.setIsActive(true);
            detail.setIsDeleted(false);
            detail.setCreatedBy(request.getCreatedBy());

            details.add(detail);
        }

        detailRepository.saveAll(details);
    }

    // SAVE TERMS AND CONDITIONS
    private void saveTerms(
            Long poId,
            PurchaseOrderRequest request) {

        if (request.getTermsAndConditions() == null) {
            return;
        }

        List<PurchaseOrderTC> terms = new ArrayList<>();

        for (PurchaseOrderRequest.PurchaseOrderTCRequest item
                : request.getTermsAndConditions()) {

            PurchaseOrderTC tc = new PurchaseOrderTC();

            tc.setPoId(poId);
            tc.setTcNo(item.getTcNo());
            tc.setTcDescription(item.getTcDescription());
            tc.setCreatedBy(request.getCreatedBy());

            terms.add(tc);
        }

        tcRepository.saveAll(terms);
    }

    // BUILD PURCHASE ORDER RESPONSE
    private PurchaseOrderResponse buildResponse(
            PurchaseOrderMaster master) {

        PurchaseOrderResponse response =
                new PurchaseOrderResponse();

        response.setPoId(master.getPoId());
        response.setPoNo(master.getPoNo());
        response.setPoDate(master.getPoDate());

        response.setSupplierId(master.getSupplierId());
        response.setSupplierName(master.getSupplierName());

        response.setPoGrossAmount(master.getPoGrossAmount());
        response.setPoDiscountAmount(master.getPoDiscountAmount());
        response.setPoTaxAmount(master.getPoTaxAmount());
        response.setPoRoundOff(master.getPoRoundOff());
        response.setPoTotalAmount(master.getPoTotalAmount());

        response.setPoRemarks(master.getPoRemarks());
        response.setPoStatus(master.getPoStatus());

        // Map database-generated CreatedDate
        response.setCreatedDate(master.getCreatedDate());

        // Fetch active medicine details
        List<PurchaseOrderResponse.PurchaseOrderDetailResponse>
                detailResponses = new ArrayList<>();

        List<PurchaseOrderDetail> details =
                detailRepository.findByPoId(master.getPoId());

        for (PurchaseOrderDetail detail : details) {

            if (Boolean.TRUE.equals(detail.getIsDeleted())
                    || !Boolean.TRUE.equals(detail.getIsActive())) {
                continue;
            }

            PurchaseOrderResponse.PurchaseOrderDetailResponse item =
                    new PurchaseOrderResponse.PurchaseOrderDetailResponse();

            item.setPoDetailId(detail.getPoDetailId());
            item.setProductId(detail.getProductId());
            item.setProductName(detail.getProductName());

            item.setQty(detail.getQty());
            item.setFreeQty(detail.getFreeQty());
            item.setRate(detail.getRate());

            item.setDiscountPercent(detail.getDiscountPercent());
            item.setDiscountAmount(detail.getDiscountAmount());

            item.setGrossAmount(detail.getGrossAmount());
            item.setTaxableAmount(detail.getTaxableAmount());

            item.setGstPercent(detail.getGstPercent());
            item.setTaxAmount(detail.getTaxAmount());
            item.setAmount(detail.getAmount());

            detailResponses.add(item);
        }

        response.setDetails(detailResponses);

        // Fetch Terms and Conditions
        List<PurchaseOrderResponse.PurchaseOrderTCResponse>
                tcResponses = new ArrayList<>();

        List<PurchaseOrderTC> terms =
                tcRepository.findByPoId(master.getPoId());

        for (PurchaseOrderTC tc : terms) {

            PurchaseOrderResponse.PurchaseOrderTCResponse item =
                    new PurchaseOrderResponse.PurchaseOrderTCResponse();

            item.setPoTcId(tc.getPoTcId());
            item.setTcNo(tc.getTcNo());
            item.setTcDescription(tc.getTcDescription());

            tcResponses.add(item);
        }

        response.setTermsAndConditions(tcResponses);

        return response;
    }

    // GET ACTIVE PURCHASE ORDER MASTER
    private PurchaseOrderMaster getActiveMaster(Long poId) {

        if (poId == null || poId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid Purchase Order ID"
            );
        }

        PurchaseOrderMaster master =
                masterRepository.findById(poId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Purchase Order not found: " + poId
                                )
                        );

        if (Boolean.TRUE.equals(master.getIsDeleted())
                || !Boolean.TRUE.equals(master.getIsActive())) {

            throw new IllegalArgumentException(
                    "Purchase Order is inactive or deleted"
            );
        }

        return master;
    }

    // VALIDATE PURCHASE ORDER REQUEST
    private void validateRequest(PurchaseOrderRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Purchase Order request cannot be empty"
            );
        }

        if (request.getPoNo() == null
                || request.getPoNo().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Purchase Order number is required"
            );
        }

        if (request.getPoDate() == null) {
            throw new IllegalArgumentException(
                    "Purchase Order date is required"
            );
        }

        if (request.getSupplierId() == null
                || request.getSupplierId() <= 0) {

            throw new IllegalArgumentException(
                    "Valid Supplier ID is required"
            );
        }

        if (request.getDetails() == null
                || request.getDetails().isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one medicine is required"
            );
        }

        for (PurchaseOrderRequest.PurchaseOrderDetailRequest item
                : request.getDetails()) {

            if (item.getProductId() == null
                    || item.getProductId() <= 0) {

                throw new IllegalArgumentException(
                        "Valid Product ID is required"
                );
            }

            if (item.getQty() == null
                    || item.getQty().compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Medicine quantity must be greater than zero"
                );
            }

            if (value(item.getFreeQty()).compareTo(BigDecimal.ZERO) < 0
                    || value(item.getRate()).compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "Free quantity and rate cannot be negative"
                );
            }

            BigDecimal discountPercent =
                    value(item.getDiscountPercent());

            BigDecimal gstPercent = value(item.getGstPercent());

            if (discountPercent.compareTo(BigDecimal.ZERO) < 0
                    || discountPercent.compareTo(new BigDecimal("100")) > 0) {

                throw new IllegalArgumentException(
                        "Discount percentage must be between 0 and 100"
                );
            }

            if (gstPercent.compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "GST percentage cannot be negative"
                );
            }

            if (value(item.getDiscountAmount())
                    .compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "Discount amount cannot be negative"
                );
            }
        }
    }

    private BigDecimal value(BigDecimal amount) {

        return amount == null ? BigDecimal.ZERO : amount;
    }
}

package com.deesha.medicine_distribution.serviceImpl;

import com.deesha.medicine_distribution.service.PurchaseOrderService;
import com.deesha.medicine_distribution.service.DirectPurchaseCatalogService;

import com.deesha.medicine_distribution.dto.DirectProductResponse;
import com.deesha.medicine_distribution.dto.PurchaseOrderRequest;
import com.deesha.medicine_distribution.dto.PurchaseOrderResponse;
import com.deesha.medicine_distribution.dto.POApprovalRequest;

import com.deesha.medicine_distribution.model.Companies;
import com.deesha.medicine_distribution.model.PurchaseOrderMaster;
import com.deesha.medicine_distribution.model.PurchaseOrderDetail;
import com.deesha.medicine_distribution.model.PurchaseOrderTC;
import com.deesha.medicine_distribution.model.QuotationDetail;
import com.deesha.medicine_distribution.model.UserModel;

import com.deesha.medicine_distribution.repository.PurchaseOrderMasterRepository;
import com.deesha.medicine_distribution.repository.PurchaseOrderDetailRepository;
import com.deesha.medicine_distribution.repository.PurchaseOrderTCRepository;
import com.deesha.medicine_distribution.repository.CompaniesRepository;
import com.deesha.medicine_distribution.repository.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.TreeMap;
import java.util.Map;

@Service
@Transactional
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderMasterRepository masterRepository;

    private final PurchaseOrderDetailRepository detailRepository;

    private final PurchaseOrderTCRepository tcRepository;

    private final CompaniesRepository companiesRepository;

    // KAJAL: APPROVAL

    private final UserRepository userRepository;

    // SHRUTI: WITHOUT QUOTATION

    private final DirectPurchaseCatalogService directCatalog;

    @PersistenceContext
    private EntityManager entityManager;

    // MERGED CONSTRUCTOR

    public PurchaseOrderServiceImpl(
            PurchaseOrderMasterRepository masterRepository,
            PurchaseOrderDetailRepository detailRepository,
            PurchaseOrderTCRepository tcRepository,
            CompaniesRepository companiesRepository,
            DirectPurchaseCatalogService directCatalog,
            UserRepository userRepository) {

        this.masterRepository = masterRepository;
        this.detailRepository = detailRepository;
        this.tcRepository = tcRepository;
        this.companiesRepository = companiesRepository;

        this.directCatalog = directCatalog;

        this.userRepository = userRepository;
    }

    // =====================================
    // SAVE PURCHASE ORDER WITH QUOTATION
    // =====================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseOrderResponse savePurchaseOrder(
            PurchaseOrderRequest request) {

        validateRequest(request);

        validateAvailableQuantity(request, null);

        PurchaseOrderMaster master = new PurchaseOrderMaster();

        setMasterFields(master, request);

        master.setPoStatus("Submitted");
        master.setIsActive(true);
        master.setIsDeleted(false);
        master.setCreatedBy(request.getCreatedBy());

        PurchaseOrderMaster savedMaster =
                masterRepository.save(master);

        entityManager.flush();

        entityManager.refresh(savedMaster);

        saveDetails(savedMaster.getPoId(), request);

        saveTerms(savedMaster.getPoId(), request);

        return buildResponse(savedMaster);
    }

    // =====================================
    // SHRUTI: SAVE WITHOUT QUOTATION
    // =====================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseOrderResponse saveDirectPurchaseOrder(
            PurchaseOrderRequest request) {

        validateDirectRequest(request);

        Companies supplier = companiesRepository
                .findActiveSupplierById(request.getSupplierId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Distributor (supplier) not found or inactive"
                        ));

        List<PurchaseOrderDetail> details = new ArrayList<>();

        BigDecimal grossTotal = BigDecimal.ZERO;
        BigDecimal discountTotal = BigDecimal.ZERO;
        BigDecimal taxTotal = BigDecimal.ZERO;

        for (PurchaseOrderRequest.PurchaseOrderDetailRequest item
                : request.getDetails()) {

            DirectProductResponse product =
                    directCatalog.requireProduct(
                            request.getSupplierId(),
                            item.getProductId()
                    );

            PurchaseOrderDetail detail = calculateDirectDetail(
                    product,
                    item.getQty(),
                    request
            );

            details.add(detail);

            grossTotal = grossTotal.add(
                    detail.getGrossAmount()
            );

            discountTotal = discountTotal.add(
                    detail.getDiscountAmount()
            );

            taxTotal = taxTotal.add(
                    detail.getTaxAmount()
            );
        }

        BigDecimal net = grossTotal
                .subtract(discountTotal)
                .add(taxTotal);

        BigDecimal roundedTotal = net.setScale(
                0,
                RoundingMode.HALF_UP
        );

        BigDecimal roundOff = roundedTotal.subtract(net);

        PurchaseOrderMaster master = new PurchaseOrderMaster();

        master.setPoNo(request.getPoNo().trim());
        master.setPoDate(request.getPoDate());

        // WITHOUT QUOTATION

        master.setQuotationId(null);
        master.setQuotationNo(null);

        master.setSupplierId(supplier.getCompanyId());
        master.setSupplierName(supplier.getCompanyName());

        master.setPoRemarks(request.getPoRemarks());

        master.setPoGrossAmount(grossTotal);
        master.setPoDiscountAmount(discountTotal);
        master.setPoTaxAmount(taxTotal);
        master.setPoRoundOff(roundOff);

        master.setPoTotalAmount(
                roundedTotal.setScale(2)
        );

        master.setPoStatus("Submitted");

        master.setIsActive(true);
        master.setIsDeleted(false);

        master.setCreatedBy(request.getCreatedBy());

        PurchaseOrderMaster savedMaster =
                masterRepository.save(master);

        entityManager.flush();

        entityManager.refresh(savedMaster);

        for (PurchaseOrderDetail detail : details) {

            detail.setPoId(savedMaster.getPoId());
        }

        detailRepository.saveAll(details);

        saveTerms(savedMaster.getPoId(), request);

        return buildResponse(savedMaster);
    }

    // =====================================
    // VALIDATE DIRECT PURCHASE ORDER
    // =====================================

    private void validateDirectRequest(
            PurchaseOrderRequest request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Purchase Order request cannot be empty"
            );
        }

        if (request.getPoNo() == null ||
                request.getPoNo().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Purchase Order number is required"
            );
        }

        if (request.getPoDate() == null) {

            throw new IllegalArgumentException(
                    "Purchase Order date is required"
            );
        }

        if (request.getSupplierId() == null ||
                request.getSupplierId() <= 0) {

            throw new IllegalArgumentException(
                    "Valid Distributor ID is required"
            );
        }

        if (request.getQuotationId() != null ||
                (request.getQuotationNo() != null &&
                 !request.getQuotationNo().isBlank())) {

            throw new IllegalArgumentException(
                    "Without Quotation orders must not reference a quotation"
            );
        }

        if (request.getDetails() == null ||
                request.getDetails().isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one medicine is required"
            );
        }

        Set<Long> selectedProducts = new HashSet<>();

        for (PurchaseOrderRequest.PurchaseOrderDetailRequest item
                : request.getDetails()) {

            if (item == null ||
                    item.getProductId() == null ||
                    item.getProductId() <= 0) {

                throw new IllegalArgumentException(
                        "Valid Product ID is required"
                );
            }

            if (item.getQuotationDetailId() != null) {

                throw new IllegalArgumentException(
                        "Without Quotation orders must not reference quotation details"
                );
            }

            BigDecimal qty = item.getQty();

            if (qty == null ||
                    qty.signum() <= 0 ||
                    qty.stripTrailingZeros().scale() > 0) {

                throw new IllegalArgumentException(
                        "Medicine quantity must be a positive whole number"
                );
            }

            if (!selectedProducts.add(item.getProductId())) {

                throw new IllegalArgumentException(
                        "Duplicate medicine: combine its purchase quantity"
                );
            }
        }
    }

    // =====================================
    // AUTOMATIC DISCOUNT AND FREE QUANTITY
    // =====================================

    private PurchaseOrderDetail calculateDirectDetail(
            DirectProductResponse product,
            BigDecimal qty,
            PurchaseOrderRequest request) {

        BigDecimal rate = product.purchaseRate()
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal gstPercent =
                value(product.gstPercent());

        if (rate.signum() <= 0 ||
                gstPercent.signum() < 0 ||
                gstPercent.compareTo(
                        BigDecimal.valueOf(100)
                ) > 0) {

            throw new IllegalStateException(
                    "Invalid supplier rate or product GST"
            );
        }

        int highestMinQty = 0;

        BigDecimal discountPercent = BigDecimal.ZERO;

        // AUTOMATIC DISCOUNT

        if (product.discountSlabs() != null) {

            for (DirectProductResponse.DiscountSlab slab
                    : product.discountSlabs()) {

                if (slab.minQty() > highestMinQty &&
                        qty.compareTo(
                                BigDecimal.valueOf(slab.minQty())
                        ) >= 0) {

                    highestMinQty = slab.minQty();

                    discountPercent = slab.percent();
                }
            }
        }

        // AUTOMATIC FREE QUANTITY

        BigDecimal freeQty = BigDecimal.ZERO;

        if (product.buyQty() > 0 &&
                product.freeQty() > 0) {

            freeQty = qty.divideToIntegralValue(
                    BigDecimal.valueOf(product.buyQty())
            ).multiply(
                    BigDecimal.valueOf(product.freeQty())
            );
        }

        BigDecimal lineGross = qty.multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal lineDiscount = lineGross
                .multiply(discountPercent)
                .divide(
                        BigDecimal.valueOf(100),
                        2,
                        RoundingMode.HALF_UP
                );

        BigDecimal taxable =
                lineGross.subtract(lineDiscount);

        BigDecimal tax = taxable
                .multiply(gstPercent)
                .divide(
                        BigDecimal.valueOf(100),
                        2,
                        RoundingMode.HALF_UP
                );

        PurchaseOrderDetail detail =
                new PurchaseOrderDetail();

        detail.setProductId(product.productId());

        detail.setQuotationDetailId(null);

        detail.setProductName(product.productName());

        detail.setQty(qty);

        detail.setFreeQty(freeQty);

        detail.setRate(rate);

        detail.setDiscountPercent(discountPercent);

        detail.setDiscountAmount(lineDiscount);

        detail.setGrossAmount(lineGross);

        detail.setTaxableAmount(taxable);

        detail.setGstPercent(gstPercent);

        detail.setTaxAmount(tax);

        detail.setAmount(taxable.add(tax));

        detail.setIsActive(true);

        detail.setIsDeleted(false);

        detail.setCreatedBy(request.getCreatedBy());

        return detail;
    }

    // =====================================
    // GET PURCHASE ORDER BY ID
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public PurchaseOrderResponse getPurchaseOrderById(
            Long poId) {

        PurchaseOrderMaster master =
                getActiveMaster(poId);

        return buildResponse(master);
    }

    // =====================================
    // GET ALL PURCHASE ORDERS
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> getAllPurchaseOrders() {

        List<PurchaseOrderResponse> responses =
                new ArrayList<>();

        List<PurchaseOrderMaster> masters =
                masterRepository.findAll();

        for (PurchaseOrderMaster master : masters) {

            if (!Boolean.TRUE.equals(master.getIsDeleted()) &&
                    Boolean.TRUE.equals(master.getIsActive())) {

                responses.add(buildResponse(master));
            }
        }

        return responses;
    }

    // =====================================
    // UPDATE PURCHASE ORDER
    // =====================================

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseOrderResponse updatePurchaseOrder(
            Long poId,
            PurchaseOrderRequest request) {

        validateRequest(request);

        PurchaseOrderMaster master =
                getActiveMaster(poId);

        entityManager.refresh(
                master,
                LockModeType.PESSIMISTIC_WRITE
        );

        validateAvailableQuantity(request, master);

        setMasterFields(master, request);

        master.setUpdatedBy(request.getCreatedBy());

        master.setUpdatedDate(LocalDateTime.now());

        PurchaseOrderMaster updatedMaster =
                masterRepository.save(master);

        List<PurchaseOrderDetail> oldDetails =
                detailRepository.findByPoId(poId);

        for (PurchaseOrderDetail detail : oldDetails) {

            detail.setIsActive(false);
            detail.setIsDeleted(true);
        }

        detailRepository.saveAll(oldDetails);

        saveDetails(poId, request);

        List<PurchaseOrderTC> oldTerms =
                tcRepository.findByPoId(poId);

        tcRepository.deleteAll(oldTerms);

        saveTerms(poId, request);

        return buildResponse(updatedMaster);
    }

    // =====================================
    // DELETE PURCHASE ORDER
    // =====================================

    @Override
    public void deletePurchaseOrder(Long poId) {

        PurchaseOrderMaster master =
                getActiveMaster(poId);

        master.setIsActive(false);
        master.setIsDeleted(true);
        master.setDeletedDate(LocalDateTime.now());

        masterRepository.save(master);

        List<PurchaseOrderDetail> details =
                detailRepository.findByPoId(poId);

        for (PurchaseOrderDetail detail : details) {

            detail.setIsActive(false);
            detail.setIsDeleted(true);
        }

        detailRepository.saveAll(details);

        List<PurchaseOrderTC> terms =
                tcRepository.findByPoId(poId);

        tcRepository.deleteAll(terms);
    }

    // =====================================
    // SET PURCHASE ORDER MASTER FIELDS
    // =====================================

    private void setMasterFields(
            PurchaseOrderMaster master,
            PurchaseOrderRequest request) {

        master.setPoNo(request.getPoNo().trim());

        master.setPoDate(request.getPoDate());

        master.setQuotationId(request.getQuotationId());

        master.setQuotationNo(request.getQuotationNo());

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

            BigDecimal taxable =
                    lineGross.subtract(lineDiscount);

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

        BigDecimal roundOff =
                value(request.getPoRoundOff());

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

    // =====================================
    // SAVE PURCHASE ORDER DETAILS
    // =====================================

    private void saveDetails(
            Long poId,
            PurchaseOrderRequest request) {

        List<PurchaseOrderDetail> details =
                new ArrayList<>();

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

            BigDecimal taxable =
                    gross.subtract(discount);

            BigDecimal gstPercent =
                    value(item.getGstPercent());

            BigDecimal tax = taxable
                    .multiply(gstPercent)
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

            detail.setQuotationDetailId(
                    item.getQuotationDetailId()
            );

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

    // =====================================
    // SAVE TERMS AND CONDITIONS
    // =====================================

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

    // =====================================
    // GET PENDING PURCHASE ORDERS
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse>
    getPendingPurchaseOrdersForAdmin(Integer retailerId) {

        if (retailerId == null || retailerId <= 0) {

            throw new IllegalArgumentException(
                    "Valid Retailer ID is required."
            );
        }

        List<PurchaseOrderMaster> pendingPOs =
                masterRepository.findPendingPOsForAdmin(retailerId);

        List<PurchaseOrderResponse> responses =
                new ArrayList<>();

        for (PurchaseOrderMaster master : pendingPOs) {

            responses.add(buildResponse(master));
        }

        return responses;
    }

    // =====================================
    // KAJAL: APPROVE PURCHASE ORDER
    // =====================================

    @Override
    public PurchaseOrderResponse approvePurchaseOrder(
            Long poId,
            POApprovalRequest request) {

        return processPurchaseOrderApproval(
                poId,
                request,
                true
        );
    }

    // =====================================
    // KAJAL: REJECT PURCHASE ORDER
    // =====================================

    @Override
    public PurchaseOrderResponse rejectPurchaseOrder(
            Long poId,
            POApprovalRequest request) {

        return processPurchaseOrderApproval(
                poId,
                request,
                false
        );
    }

    // =====================================
    // KAJAL: PROCESS PURCHASE ORDER APPROVAL
    // =====================================

    private PurchaseOrderResponse processPurchaseOrderApproval(
            Long poId,
            POApprovalRequest request,
            boolean approve) {

        if (poId == null || poId <= 0) {

            throw new IllegalArgumentException(
                    "Valid PO ID is required"
            );
        }

        if (request == null) {

            throw new IllegalArgumentException(
                    "Approval request is required"
            );
        }

        if (!approve &&
                (request.getRemarks() == null ||
                 request.getRemarks().trim().isEmpty())) {

            throw new IllegalArgumentException(
                    "Remarks are required when rejecting a Purchase Order"
            );
        }

        PurchaseOrderMaster master = entityManager.find(
                PurchaseOrderMaster.class,
                poId,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (master == null) {

            throw new RuntimeException(
                    "Purchase Order not found"
            );
        }

        if (!Boolean.TRUE.equals(master.getIsActive()) ||
                Boolean.TRUE.equals(master.getIsDeleted())) {

            throw new RuntimeException(
                    "Purchase Order is inactive or deleted"
            );
        }

        if (!"Pending".equalsIgnoreCase(master.getApprovalStatus())) {

            throw new RuntimeException(
                    "Purchase Order is not pending for approval"
            );
        }

        if (!"Draft".equalsIgnoreCase(master.getPoStatus())) {

            throw new RuntimeException(
                    "Only Draft Purchase Orders can be approved or rejected"
            );
        }

        UserModel admin = validateAdminForPurchaseOrder(
                request.getAdminUserId(),
                master
        );

        master.setApprovedBy(
                admin.getUserId().longValue()
        );

        master.setApprovedDate(LocalDateTime.now());

        master.setApprovalRemarks(request.getRemarks());

        if (approve) {

            master.setApprovalStatus("Approved");

            master.setPoStatus("Submitted");

        } else {

            master.setApprovalStatus("Rejected");
        }

        PurchaseOrderMaster savedMaster =
                masterRepository.save(master);

        return buildResponse(savedMaster);
    }

    // =====================================
    // BUILD PURCHASE ORDER RESPONSE
    // =====================================

    private PurchaseOrderResponse buildResponse(
            PurchaseOrderMaster master) {

        PurchaseOrderResponse response =
                new PurchaseOrderResponse();

        response.setPoId(master.getPoId());

        response.setPoNo(master.getPoNo());

        response.setPoDate(master.getPoDate());

        response.setQuotationId(master.getQuotationId());

        response.setQuotationNo(master.getQuotationNo());

        response.setSupplierId(master.getSupplierId());

        response.setSupplierName(master.getSupplierName());

        response.setRetailerId(master.getRetailerId());

        response.setPoSource(master.getPoSource());

        // APPROVAL INFORMATION

        response.setApprovalStatus(master.getApprovalStatus());

        response.setApprovedBy(master.getApprovedBy());

        response.setApprovedDate(master.getApprovedDate());

        response.setApprovalRemarks(master.getApprovalRemarks());

        // ORDER AMOUNTS

        response.setPoGrossAmount(master.getPoGrossAmount());

        response.setPoDiscountAmount(
                master.getPoDiscountAmount()
        );

        response.setPoTaxAmount(master.getPoTaxAmount());

        response.setPoRoundOff(master.getPoRoundOff());

        response.setPoTotalAmount(master.getPoTotalAmount());

        response.setPoRemarks(master.getPoRemarks());

        response.setPoStatus(master.getPoStatus());

        response.setCreatedDate(master.getCreatedDate());

        // FETCH MEDICINES

        List<PurchaseOrderResponse.PurchaseOrderDetailResponse>
                detailResponses = new ArrayList<>();

        List<PurchaseOrderDetail> details =
                detailRepository.findByPoId(master.getPoId());

        for (PurchaseOrderDetail detail : details) {

            if (Boolean.TRUE.equals(detail.getIsDeleted()) ||
                    !Boolean.TRUE.equals(detail.getIsActive())) {

                continue;
            }

            PurchaseOrderResponse.PurchaseOrderDetailResponse item =
                    new PurchaseOrderResponse.PurchaseOrderDetailResponse();

            item.setPoDetailId(detail.getPoDetailId());

            item.setProductId(detail.getProductId());

            item.setQuotationDetailId(
                    detail.getQuotationDetailId()
            );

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

        // FETCH TERMS AND CONDITIONS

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

    // =====================================
    // GET ACTIVE PURCHASE ORDER MASTER
    // =====================================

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

        if (Boolean.TRUE.equals(master.getIsDeleted()) ||
                !Boolean.TRUE.equals(master.getIsActive())) {

            throw new IllegalArgumentException(
                    "Purchase Order is inactive or deleted"
            );
        }

        return master;
    }

    // =====================================
    // VALIDATE PURCHASE ORDER REQUEST
    // =====================================

    private void validateRequest(PurchaseOrderRequest request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Purchase Order request cannot be empty"
            );
        }

        if (request.getPoNo() == null ||
                request.getPoNo().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Purchase Order number is required"
            );
        }

        if (request.getPoDate() == null) {

            throw new IllegalArgumentException(
                    "Purchase Order date is required"
            );
        }

        if (request.getSupplierId() == null ||
                request.getSupplierId() <= 0) {

            throw new IllegalArgumentException(
                    "Valid Supplier ID is required"
            );
        }

        if (request.getDetails() == null ||
                request.getDetails().isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one medicine is required"
            );
        }

        for (PurchaseOrderRequest.PurchaseOrderDetailRequest item
                : request.getDetails()) {

            if (item.getProductId() == null ||
                    item.getProductId() <= 0) {

                throw new IllegalArgumentException(
                        "Valid Product ID is required"
                );
            }

            if (item.getQty() == null ||
                    item.getQty().compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Medicine quantity must be greater than zero"
                );
            }

            if (item.getQty().stripTrailingZeros().scale() > 0) {

                throw new IllegalArgumentException(
                        "Quantity must be a whole number"
                );
            }

            if (value(item.getFreeQty())
                    .compareTo(BigDecimal.ZERO) < 0 ||
                    value(item.getRate())
                            .compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "Free quantity and rate cannot be negative"
                );
            }

            BigDecimal discountPercent =
                    value(item.getDiscountPercent());

            BigDecimal gstPercent =
                    value(item.getGstPercent());

            if (discountPercent.compareTo(BigDecimal.ZERO) < 0 ||
                    discountPercent.compareTo(
                            new BigDecimal("100")
                    ) > 0) {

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

    // =====================================
    // VALIDATE QUOTATION REMAINING QUANTITY
    // =====================================

    private void validateAvailableQuantity(
            PurchaseOrderRequest request,
            PurchaseOrderMaster existing) {

        Map<Long, BigDecimal> requested = new TreeMap<>();

        for (PurchaseOrderRequest.PurchaseOrderDetailRequest item
                : request.getDetails()) {

            Long id = item.getQuotationDetailId();

            if (id == null ||
                    id <= 0 ||
                    request.getQuotationId() == null) {

                throw new IllegalArgumentException(
                        "Quotation detail ID is required"
                );
            }

            requested.merge(
                    id,
                    item.getQty(),
                    BigDecimal::add
            );
        }

        for (Long id : requested.keySet()) {

            QuotationDetail q = entityManager.find(
                    QuotationDetail.class,
                    id,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (q == null ||
                    !Boolean.TRUE.equals(q.getIsActive()) ||
                    Boolean.TRUE.equals(q.getIsDeleted()) ||
                    !request.getQuotationId().equals(q.getQuotationId())) {

                throw new IllegalArgumentException(
                        "Invalid quotation detail: " + id
                );
            }

            for (PurchaseOrderRequest.PurchaseOrderDetailRequest item
                    : request.getDetails()) {

                if (id.equals(item.getQuotationDetailId()) &&
                        !item.getProductId().equals(q.getProductId())) {

                    throw new IllegalArgumentException(
                            "Product does not match quotation"
                    );
                }
            }

            BigDecimal ordered =
                    value(detailRepository.getOrderedQuantity(id));

            if (existing != null &&
                    List.of(
                            "Submitted",
                            "Partially_Received",
                            "Received"
                    ).contains(existing.getPoStatus())) {

                for (PurchaseOrderDetail old
                        : detailRepository.findByPoId(existing.getPoId())) {

                    if (id.equals(old.getQuotationDetailId()) &&
                            Boolean.TRUE.equals(old.getIsActive()) &&
                            !Boolean.TRUE.equals(old.getIsDeleted())) {

                        ordered = ordered.subtract(
                                value(old.getQty())
                        );
                    }
                }
            }

            BigDecimal remaining = value(q.getQuantity())
                    .subtract(ordered);

            if (requested.get(id).compareTo(remaining) > 0) {

                throw new IllegalArgumentException(
                        "Quantity exceeds remaining quantity: "
                                + q.getProductName()
                                + " (" + remaining + ")"
                );
            }
        }
    }

    // =====================================
    // NULL SAFE BIG DECIMAL
    // =====================================

    private BigDecimal value(BigDecimal amount) {

        return amount == null
                ? BigDecimal.ZERO
                : amount;
    }

    // =====================================
    // KAJAL: VALIDATE ADMIN FOR APPROVAL
    // =====================================

    private UserModel validateAdminForPurchaseOrder(
            Integer adminUserId,
            PurchaseOrderMaster master) {

        if (adminUserId == null || adminUserId <= 0) {

            throw new RuntimeException(
                    "Valid Admin User ID is required"
            );
        }

        UserModel admin = userRepository.findById(adminUserId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Admin user not found"
                        )
                );

        if (!Boolean.TRUE.equals(admin.getIsActive())) {

            throw new RuntimeException(
                    "Admin user is inactive"
            );
        }

        if (admin.getRole() == null) {

            throw new RuntimeException(
                    "User role not assigned"
            );
        }

        if (!Boolean.TRUE.equals(admin.getRole().getActive())) {

            throw new RuntimeException(
                    "Admin role is inactive"
            );
        }

        if (!"ADMIN".equalsIgnoreCase(
                admin.getRole().getRoleName()
        )) {

            throw new RuntimeException(
                    "Only Admin can approve or reject Purchase Orders"
            );
        }

        if (admin.getCompanyId() == null ||
                !admin.getCompanyId().equals(master.getRetailerId())) {

            throw new RuntimeException(
                    "Admin does not belong to this retailer"
            );
        }

        return admin;
    }
}
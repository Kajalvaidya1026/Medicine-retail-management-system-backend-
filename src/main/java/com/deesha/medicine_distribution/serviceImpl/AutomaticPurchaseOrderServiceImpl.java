
package com.deesha.medicine_distribution.serviceImpl;

import com.deesha.medicine_distribution.model.*;
import com.deesha.medicine_distribution.repository.*;
import com.deesha.medicine_distribution.service.AutomaticPurchaseOrderService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AutomaticPurchaseOrderServiceImpl
        implements AutomaticPurchaseOrderService {

    private final RetailerInventoryRepository inventoryRepository;
    private final ProductMasterRepository productRepository;
    private final CompaniesRepository companiesRepository;
    private final PurchaseOrderMasterRepository masterRepository;
    private final PurchaseOrderDetailRepository detailRepository;

    public AutomaticPurchaseOrderServiceImpl(
            RetailerInventoryRepository inventoryRepository,
            ProductMasterRepository productRepository,
            CompaniesRepository companiesRepository,
            PurchaseOrderMasterRepository masterRepository,
            PurchaseOrderDetailRepository detailRepository) {

        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.companiesRepository = companiesRepository;
        this.masterRepository = masterRepository;
        this.detailRepository = detailRepository;
    }

    @Override
    @Transactional
    public String generateAutomaticPurchaseOrders(Integer retailerId) {

        if (retailerId == null || retailerId <= 0) {
            throw new IllegalArgumentException("Valid Retailer ID is required");
        }

        List<RetailerInventory> lowStockItems =
                inventoryRepository.findLowStockByRetailerId(retailerId);

        if (lowStockItems.isEmpty()) {
            return "No low-stock medicines found.";
        }

        Map<Integer, List<RetailerInventory>> supplierItems =
                new LinkedHashMap<>();

        int skippedItems = 0;

        for (RetailerInventory inventory : lowStockItems) {

            Integer supplierId = inventory.getPreferredSupplierId();

            BigDecimal available = inventory.getAvailableQty();
            BigDecimal maximum = inventory.getMaximumQty();

            if (supplierId == null
                    || available == null
                    || maximum == null
                    || maximum.compareTo(available) <= 0) {

                skippedItems++;
                continue;
            }

            supplierItems
                    .computeIfAbsent(supplierId, key -> new ArrayList<>())
                    .add(inventory);
        }

        int createdPOs = 0;

        for (Map.Entry<Integer, List<RetailerInventory>> entry
                : supplierItems.entrySet()) {

            Integer supplierId = entry.getKey();

            // Avoid creating another pending automatic PO
            Optional<PurchaseOrderMaster> existingPO =
                    masterRepository.findPendingAutomaticPO(
                            retailerId, supplierId);

            if (existingPO.isPresent()) {
                skippedItems += entry.getValue().size();
                continue;
            }

            Optional<Companies> supplierOptional =
                    companiesRepository.findActiveSupplierById(supplierId);

            if (supplierOptional.isEmpty()) {
                skippedItems += entry.getValue().size();
                continue;
            }

            Companies supplier = supplierOptional.get();

            PurchaseOrderMaster master = new PurchaseOrderMaster();

            master.setPoNo(
                    "PO-" + System.currentTimeMillis() + "-" + supplierId
            );

            master.setPoDate(LocalDateTime.now());
            master.setSupplierId(supplierId);
            master.setSupplierName(supplier.getCompanyName());
            master.setRetailerId(retailerId);

            master.setPoStatus("Draft");
            master.setApprovalStatus("Pending");
            master.setPoSource("AUTO");

            master.setPoRemarks("Automatically generated due to low stock.");

            master.setIsActive(true);
            master.setIsDeleted(false);

            BigDecimal grossTotal = BigDecimal.ZERO;
            BigDecimal discountTotal = BigDecimal.ZERO;
            BigDecimal taxTotal = BigDecimal.ZERO;
            BigDecimal netTotal = BigDecimal.ZERO;

            List<PurchaseOrderDetail> details = new ArrayList<>();

            for (RetailerInventory inventory : entry.getValue()) {

                BigDecimal available = inventory.getAvailableQty();
                BigDecimal maximum = inventory.getMaximumQty();

                BigDecimal orderQty = maximum.subtract(available);

                if (orderQty.compareTo(BigDecimal.ZERO) <= 0) {
                    skippedItems++;
                    continue;
                }

                Optional<ProductMaster> productOptional =
                        productRepository.findByProductIdAndIsActiveTrue(
                                inventory.getProductId());

                if (productOptional.isEmpty()) {
                    skippedItems++;
                    continue;
                }

                ProductMaster product = productOptional.get();

                BigDecimal rate = product.getPurchaseRate();
                BigDecimal gst = product.getGstPercent();

                if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0) {
                    skippedItems++;
                    continue;
                }

                if (gst == null) {
                    gst = BigDecimal.ZERO;
                }

                BigDecimal grossAmount = orderQty
                        .multiply(rate)
                        .setScale(2, RoundingMode.HALF_UP);

                BigDecimal discount = BigDecimal.ZERO;

                BigDecimal taxableAmount = grossAmount.subtract(discount);

                BigDecimal taxAmount = taxableAmount
                        .multiply(gst)
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

                BigDecimal amount = taxableAmount.add(taxAmount);

                PurchaseOrderDetail detail = new PurchaseOrderDetail();

                detail.setProductId(product.getProductId());
                detail.setProductName(product.getProductName());

                detail.setQty(orderQty);
                detail.setFreeQty(BigDecimal.ZERO);

                detail.setRate(rate);
                detail.setDiscountPercent(BigDecimal.ZERO);
                detail.setDiscountAmount(discount);

                detail.setGrossAmount(grossAmount);
                detail.setTaxableAmount(taxableAmount);

                detail.setGstPercent(gst);
                detail.setTaxAmount(taxAmount);
                detail.setAmount(amount);

                detail.setIsActive(true);
                detail.setIsDeleted(false);

                details.add(detail);

                grossTotal = grossTotal.add(grossAmount);
                discountTotal = discountTotal.add(discount);
                taxTotal = taxTotal.add(taxAmount);
                netTotal = netTotal.add(amount);
            }

            if (details.isEmpty()) {
                continue;
            }

            master.setPoGrossAmount(grossTotal);
            master.setPoDiscountAmount(discountTotal);
            master.setPoTaxAmount(taxTotal);
            master.setPoRoundOff(BigDecimal.ZERO);
            master.setPoTotalAmount(netTotal);

            PurchaseOrderMaster savedMaster =
                    masterRepository.save(master);

            for (PurchaseOrderDetail detail : details) {
                detail.setPoId(savedMaster.getPoId());
            }

            detailRepository.saveAll(details);

            createdPOs++;
        }

        return "Automatic PO generation completed. "
                + "Created POs: " + createdPOs
                + ", Skipped items: " + skippedItems;
    }
}

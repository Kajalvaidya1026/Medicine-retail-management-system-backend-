package com.deesha.medicine_distribution.service;

import com.deesha.medicine_distribution.dto.PurchaseOrderRequest;
import com.deesha.medicine_distribution.dto.PurchaseOrderResponse;
import com.deesha.medicine_distribution.dto.POApprovalRequest;

import java.util.List;

public interface PurchaseOrderService {

    PurchaseOrderResponse savePurchaseOrder(
            PurchaseOrderRequest request
    );

    PurchaseOrderResponse getPurchaseOrderById(Long poId);

    List<PurchaseOrderResponse> getAllPurchaseOrders();

    PurchaseOrderResponse updatePurchaseOrder(
            Long poId,
            PurchaseOrderRequest request
    );

    void deletePurchaseOrder(Long poId);

    List<PurchaseOrderResponse> getPendingPurchaseOrdersForAdmin(
            Integer retailerId
    );

    // SHRUTI: WITHOUT QUOTATION

    PurchaseOrderResponse saveDirectPurchaseOrder(
            PurchaseOrderRequest request
    );

    // KAJAL: APPROVE PURCHASE ORDER

    PurchaseOrderResponse approvePurchaseOrder(
            Long poId,
            POApprovalRequest request
    );

    // KAJAL: REJECT PURCHASE ORDER

    PurchaseOrderResponse rejectPurchaseOrder(
            Long poId,
            POApprovalRequest request
    );
}
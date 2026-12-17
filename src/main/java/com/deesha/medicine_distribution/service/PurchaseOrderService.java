package com.deesha.medicine_distribution.services;

import com.deesha.medicine_distribution.dto.PurchaseOrderRequest;
import com.deesha.medicine_distribution.dto.PurchaseOrderResponse;

import java.util.List;

public interface PurchaseOrderService {

    PurchaseOrderResponse savePurchaseOrder(PurchaseOrderRequest request);

    PurchaseOrderResponse getPurchaseOrderById(Long poId);

    List<PurchaseOrderResponse> getAllPurchaseOrders();

    PurchaseOrderResponse updatePurchaseOrder(
            Long poId,
            PurchaseOrderRequest request
    );

    void deletePurchaseOrder(Long poId);
}
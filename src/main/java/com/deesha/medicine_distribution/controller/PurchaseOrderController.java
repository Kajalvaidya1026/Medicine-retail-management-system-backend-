
package com.deesha.medicine_distribution.controller;

import com.deesha.medicine_distribution.dto.PurchaseOrderRequest;
import com.deesha.medicine_distribution.dto.PurchaseOrderResponse;
import com.deesha.medicine_distribution.service.PurchaseOrderService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/purchase-order")
@CrossOrigin(origins = "http://localhost:5175")
public class PurchaseOrderController {

    @Autowired
    PurchaseOrderService purchaseOrderService;

    // 1. Save Purchase Order
    @PostMapping("/save")
    public ResponseEntity<PurchaseOrderResponse> savePurchaseOrder(
            @RequestBody PurchaseOrderRequest request) {

        PurchaseOrderResponse response =
                purchaseOrderService.savePurchaseOrder(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. Get Purchase Order by ID
    @GetMapping("/get/{poId}")
    public ResponseEntity<PurchaseOrderResponse> getPurchaseOrderById(
            @PathVariable Long poId) {

        PurchaseOrderResponse response =
                purchaseOrderService.getPurchaseOrderById(poId);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // 3. Get All Purchase Orders
    @GetMapping("/getAll")
    public ResponseEntity<List<PurchaseOrderResponse>> getAllPurchaseOrders() {

        List<PurchaseOrderResponse> response =
                purchaseOrderService.getAllPurchaseOrders();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // 4. Update Purchase Order
    @PutMapping("/update/{poId}")
    public ResponseEntity<PurchaseOrderResponse> updatePurchaseOrder(
            @PathVariable Long poId,
            @RequestBody PurchaseOrderRequest request) {

        PurchaseOrderResponse response =
                purchaseOrderService.updatePurchaseOrder(poId, request);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // 5. Delete Purchase Order
    @DeleteMapping("/delete/{poId}")
    public ResponseEntity<Void> deletePurchaseOrder(
            @PathVariable Long poId) {

        purchaseOrderService.deletePurchaseOrder(poId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
 
 
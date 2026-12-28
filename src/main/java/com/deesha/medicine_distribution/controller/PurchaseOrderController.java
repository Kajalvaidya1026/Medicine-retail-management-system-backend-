package com.deesha.medicine_distribution.controller;

import com.deesha.medicine_distribution.dto.PurchaseOrderRequest;
import com.deesha.medicine_distribution.dto.PurchaseOrderResponse;
import com.deesha.medicine_distribution.dto.DirectProductResponse;
import com.deesha.medicine_distribution.dto.DirectSupplierResponse;

import com.deesha.medicine_distribution.service.PurchaseOrderService;
import com.deesha.medicine_distribution.service.DirectPurchaseCatalogService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/purchase-order")
@CrossOrigin(origins = "http://localhost:5175")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final DirectPurchaseCatalogService directCatalog;

    public PurchaseOrderController(
            PurchaseOrderService purchaseOrderService,
            DirectPurchaseCatalogService directCatalog) {

        this.purchaseOrderService = purchaseOrderService;
        this.directCatalog = directCatalog;
    }

    // GET ACTIVE PRODUCTS AND SEARCH

    @GetMapping("/direct/products")
    public List<DirectProductResponse> getDirectProducts(
            @RequestParam(name = "search", defaultValue = "")
            String search) {

        return directCatalog.getProducts(search);
    }

    // GET ACTIVE SUPPLIERS

    @GetMapping("/direct/suppliers")
    public List<DirectSupplierResponse> getDirectSuppliers() {

        return directCatalog.getSuppliers();
    }

    // SAVE PURCHASE ORDER

    @PostMapping("/save")
    public ResponseEntity<PurchaseOrderResponse> savePurchaseOrder(
            @RequestBody PurchaseOrderRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(purchaseOrderService.savePurchaseOrder(request));
    }

    // GET PURCHASE ORDER BY ID

    @GetMapping("/get/{poId}")
    public ResponseEntity<PurchaseOrderResponse> getPurchaseOrderById(
            @PathVariable Long poId) {

        return ResponseEntity.ok(
                purchaseOrderService.getPurchaseOrderById(poId));
    }

    // GET ALL PURCHASE ORDERS

    @GetMapping("/getAll")
    public ResponseEntity<List<PurchaseOrderResponse>> getAllPurchaseOrders() {

        return ResponseEntity.ok(
                purchaseOrderService.getAllPurchaseOrders());
    }

    // UPDATE PURCHASE ORDER

    @PutMapping("/update/{poId}")
    public ResponseEntity<PurchaseOrderResponse> updatePurchaseOrder(
            @PathVariable Long poId,
            @RequestBody PurchaseOrderRequest request) {

        return ResponseEntity.ok(
                purchaseOrderService.updatePurchaseOrder(poId, request));
    }

    // DELETE PURCHASE ORDER

    @DeleteMapping("/delete/{poId}")
    public ResponseEntity<Void> deletePurchaseOrder(
            @PathVariable Long poId) {

        purchaseOrderService.deletePurchaseOrder(poId);

        return ResponseEntity.noContent().build();
    }

    // HANDLE VALIDATION ERRORS

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequest(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest()
                .body(Map.of("message", ex.getMessage()));
    }
}
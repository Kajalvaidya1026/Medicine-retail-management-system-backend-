package com.deesha.medicine_distribution.controller;

import com.deesha.medicine_distribution.dto.DirectProductResponse;
import com.deesha.medicine_distribution.dto.PurchaseOrderRequest;
import com.deesha.medicine_distribution.dto.PurchaseOrderResponse;
import com.deesha.medicine_distribution.service.DirectPurchaseCatalogService;
import com.deesha.medicine_distribution.service.PurchaseOrderService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/purchase-order/direct")
@CrossOrigin(origins = "http://localhost:5175")
public class DirectPurchaseCatalogController {

    private final DirectPurchaseCatalogService directCatalog;
    private final PurchaseOrderService purchaseOrderService;

    public DirectPurchaseCatalogController(
            DirectPurchaseCatalogService directCatalog,
            PurchaseOrderService purchaseOrderService) {

        this.directCatalog = directCatalog;
        this.purchaseOrderService = purchaseOrderService;
    }

    @GetMapping("/supplier-products")
    public List<DirectProductResponse> getSupplierProducts(
            @RequestParam("supplierId") Integer supplierId,
            @RequestParam(name = "search", defaultValue = "") String search) {

        return directCatalog.getProducts(supplierId, search);
    }

    // Separate save endpoint for Without Quotation only.
    @PostMapping("/save")
    public ResponseEntity<PurchaseOrderResponse> saveDirectPurchaseOrder(
            @RequestBody PurchaseOrderRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(purchaseOrderService.saveDirectPurchaseOrder(request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequest(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest()
                .body(Map.of("message", ex.getMessage()));
    }
}

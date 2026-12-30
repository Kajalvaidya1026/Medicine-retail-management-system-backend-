package com.deesha.medicine_distribution.controller;

import com.deesha.medicine_distribution.dto.PurchaseOrderRequest;
import com.deesha.medicine_distribution.dto.PurchaseOrderResponse;
import com.deesha.medicine_distribution.dto.DirectProductResponse;
import com.deesha.medicine_distribution.dto.DirectSupplierResponse;

import com.deesha.medicine_distribution.service.PurchaseOrderService;
import com.deesha.medicine_distribution.service.AutomaticPurchaseOrderService;
import com.deesha.medicine_distribution.service.DirectPurchaseCatalogService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.deesha.medicine_distribution.dto.POApprovalRequest;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/purchase-order")
@CrossOrigin(origins = "http://localhost:5175")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final DirectPurchaseCatalogService directCatalog;
    private final AutomaticPurchaseOrderService automaticPurchaseOrderService;

    public PurchaseOrderController(
            PurchaseOrderService purchaseOrderService,
            DirectPurchaseCatalogService directCatalog,
            AutomaticPurchaseOrderService automaticPurchaseOrderService) {

        this.purchaseOrderService = purchaseOrderService;
        this.directCatalog = directCatalog;
        this.automaticPurchaseOrderService = automaticPurchaseOrderService;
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

    // GENERATE AUTOMATIC PURCHASE ORDERS

    @PostMapping("/auto-generate")
    public ResponseEntity<Map<String, String>> generateAutomaticPurchaseOrders(
           @RequestParam Integer retailerId) {

        String message =
                automaticPurchaseOrderService
                    .generateAutomaticPurchaseOrders(retailerId);

        return ResponseEntity.ok(Map.of("message", message));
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

    // GET PENDING PURCHASE ORDERS FOR RETAILER ADMIN

    @GetMapping("/admin/pending")
    public ResponseEntity<List<PurchaseOrderResponse>>
            getPendingPurchaseOrdersForAdmin(
                    @RequestParam Integer retailerId) {

        return ResponseEntity.ok(
                purchaseOrderService
                        .getPendingPurchaseOrdersForAdmin(retailerId)
        );
    }
        // APPROVE PURCHASE ORDER BY ADMIN

    @PostMapping("/admin/approve/{poId}")
    public ResponseEntity<PurchaseOrderResponse> approvePurchaseOrder(
            @PathVariable Long poId,
            @RequestBody POApprovalRequest request) {

        return ResponseEntity.ok(
                purchaseOrderService.approvePurchaseOrder(poId, request)
        );
    }

    // REJECT PURCHASE ORDER BY ADMIN

    @PostMapping("/admin/reject/{poId}")
    public ResponseEntity<PurchaseOrderResponse> rejectPurchaseOrder(
            @PathVariable Long poId,
            @RequestBody POApprovalRequest request) {

        return ResponseEntity.ok(
                purchaseOrderService.rejectPurchaseOrder(poId, request)
        );
    }
}
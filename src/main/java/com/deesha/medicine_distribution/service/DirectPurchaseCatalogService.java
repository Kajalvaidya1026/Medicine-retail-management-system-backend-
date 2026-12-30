package com.deesha.medicine_distribution.service;

import com.deesha.medicine_distribution.dto.DirectProductResponse;
import com.deesha.medicine_distribution.dto.DirectSupplierResponse;

import java.util.List;

public interface DirectPurchaseCatalogService {

    // Existing methods
    List<DirectProductResponse> getProducts(String search);

    List<DirectSupplierResponse> getSuppliers();

    DirectProductResponse requireProduct(Long productId);

    DirectSupplierResponse requireSupplier(Integer supplierId);

    // NEW: Supplier-wise Product List
    List<DirectProductResponse> getProducts(
            Integer supplierId,
            String search
    );

    // NEW: Validate Supplier-wise Product
    DirectProductResponse requireProduct(
            Integer supplierId,
            Long productId
    );
}
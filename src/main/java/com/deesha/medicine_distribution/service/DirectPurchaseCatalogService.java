package com.deesha.medicine_distribution.service;

import com.deesha.medicine_distribution.dto.DirectProductResponse;
import com.deesha.medicine_distribution.dto.DirectSupplierResponse;

import java.util.List;

public interface DirectPurchaseCatalogService {

    List<DirectProductResponse> getProducts(String search);

    List<DirectSupplierResponse> getSuppliers();

    DirectProductResponse requireProduct(Long productId);

    DirectSupplierResponse requireSupplier(Integer supplierId);
}
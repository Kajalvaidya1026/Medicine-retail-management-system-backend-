package com.deesha.medicine_distribution.serviceImpl;

import com.deesha.medicine_distribution.dto.DirectProductResponse;
import com.deesha.medicine_distribution.dto.DirectSupplierResponse;

import com.deesha.medicine_distribution.model.Companies;
import com.deesha.medicine_distribution.model.ProductMaster;

import com.deesha.medicine_distribution.repository.CompaniesRepository;
import com.deesha.medicine_distribution.repository.ProductMasterRepository;

import com.deesha.medicine_distribution.service.DirectPurchaseCatalogService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DirectPurchaseCatalogServiceImpl
        implements DirectPurchaseCatalogService {

    private final CompaniesRepository companiesRepository;

    private final ProductMasterRepository productRepository;

    public DirectPurchaseCatalogServiceImpl(
            CompaniesRepository companiesRepository,
            ProductMasterRepository productRepository) {

        this.companiesRepository = companiesRepository;
        this.productRepository = productRepository;
    }

    // GET ALL ACTIVE PRODUCTS / SEARCH PRODUCTS

    @Override
    public List<DirectProductResponse> getProducts(String search) {

        String keyword = search == null
                ? ""
                : search.trim();

        return productRepository.searchActive(keyword)
                .stream()
                .map(this::mapProduct)
                .toList();
    }

    // GET ACTIVE SUPPLIERS

    @Override
    public List<DirectSupplierResponse> getSuppliers() {

        return companiesRepository.findActiveSuppliers()
                .stream()
                .map(this::mapSupplier)
                .toList();
    }

    // VALIDATE PRODUCT

    @Override
    public DirectProductResponse requireProduct(Long productId) {

        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException(
                    "Valid product ID is required");
        }

        ProductMaster product = productRepository
                .findByProductIdAndIsActiveTrue(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found or inactive"));

        return mapProduct(product);
    }

    // VALIDATE SUPPLIER

    @Override
    public DirectSupplierResponse requireSupplier(Integer supplierId) {

        if (supplierId == null || supplierId <= 0) {
            throw new IllegalArgumentException(
                    "Valid supplier ID is required");
        }

        Companies supplier = companiesRepository
                .findActiveSupplierById(supplierId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Supplier not found or inactive"));

        return mapSupplier(supplier);
    }

    // PRODUCT ENTITY TO DTO

    private DirectProductResponse mapProduct(ProductMaster product) {

        return new DirectProductResponse(
                product.getProductId(),
                product.getProductCode(),
                product.getProductName(),
                product.getPurchaseRate(),
                product.getGstPercent()
        );
    }

    // SUPPLIER ENTITY TO DTO

    private DirectSupplierResponse mapSupplier(Companies supplier) {

        return new DirectSupplierResponse(
                supplier.getCompanyId(),
                supplier.getCompanyName()
        );
    }
}
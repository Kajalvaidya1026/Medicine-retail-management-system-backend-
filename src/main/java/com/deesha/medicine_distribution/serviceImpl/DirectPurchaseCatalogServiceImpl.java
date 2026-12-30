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

import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class DirectPurchaseCatalogServiceImpl
        implements DirectPurchaseCatalogService {

    private final CompaniesRepository companiesRepository;

    private final ProductMasterRepository productRepository;

    private final ObjectMapper objectMapper;

    public DirectPurchaseCatalogServiceImpl(
            CompaniesRepository companiesRepository,
            ProductMasterRepository productRepository,
            ObjectMapper objectMapper) {

        this.companiesRepository = companiesRepository;
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    // EXISTING: GET ALL ACTIVE PRODUCTS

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

    // NEW: GET SUPPLIER-WISE PRODUCTS

    @Override
    public List<DirectProductResponse> getProducts(
            Integer supplierId,
            String search) {

        Companies supplier = requireActiveSupplier(supplierId);

        Map<Long, CatalogOffer> catalog = readCatalog(supplier);

        if (catalog.isEmpty()) {
            return List.of();
        }

        String keyword = search == null
                ? ""
                : search.trim();

        return productRepository.searchActive(keyword)
                .stream()
                .filter(product ->
                        catalog.containsKey(product.getProductId()))
                .map(product ->
                        mapSupplierProduct(
                                product,
                                catalog.get(product.getProductId())
                        ))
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

    // EXISTING: VALIDATE PRODUCT

    @Override
    public DirectProductResponse requireProduct(Long productId) {

        ProductMaster product = requireActiveProduct(productId);

        return mapProduct(product);
    }

    // NEW: VALIDATE SUPPLIER-WISE PRODUCT

    @Override
    public DirectProductResponse requireProduct(
            Integer supplierId,
            Long productId) {

        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException(
                    "Valid product ID is required");
        }

        Companies supplier = requireActiveSupplier(supplierId);

        Map<Long, CatalogOffer> catalog = readCatalog(supplier);

        CatalogOffer offer = catalog.get(productId);

        if (offer == null) {
            throw new IllegalArgumentException(
                    "Product is not available from selected supplier");
        }

        ProductMaster product = requireActiveProduct(productId);

        return mapSupplierProduct(product, offer);
    }

    // VALIDATE SUPPLIER

    @Override
    public DirectSupplierResponse requireSupplier(Integer supplierId) {

        return mapSupplier(requireActiveSupplier(supplierId));
    }

    private Companies requireActiveSupplier(Integer supplierId) {

        if (supplierId == null || supplierId <= 0) {
            throw new IllegalArgumentException(
                    "Valid supplier ID is required");
        }

        return companiesRepository
                .findActiveSupplierById(supplierId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Supplier not found or inactive"));
    }

    // VALIDATE ACTIVE PRODUCT

    private ProductMaster requireActiveProduct(Long productId) {

        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException(
                    "Valid product ID is required");
        }

        return productRepository
                .findByProductIdAndIsActiveTrue(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found or inactive"));
    }

    // READ SUPPLIER JSON CATALOG

    private Map<Long, CatalogOffer> readCatalog(Companies supplier) {

        String json = supplier.getDirectPurchaseCatalog();

        Map<Long, CatalogOffer> catalog = new LinkedHashMap<>();

        if (json == null || json.isBlank()) {
            return catalog;
        }

        CatalogOffer[] offers;

        try {
            offers = objectMapper.readValue(
                    json,
                    CatalogOffer[].class
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Invalid supplier product catalog",
                    e
            );
        }

        if (offers == null) {
            return catalog;
        }

        for (CatalogOffer offer : offers) {

            validateOffer(offer);

            if (catalog.containsKey(offer.productId())) {
                throw new IllegalStateException(
                        "Duplicate product in supplier catalog");
            }

            catalog.put(offer.productId(), offer);
        }

        return catalog;
    }

    // VALIDATE DISCOUNT AND FREE QUANTITY RULES

    private void validateOffer(CatalogOffer offer) {

        if (offer == null
                || offer.productId() == null
                || offer.productId() <= 0) {

            throw new IllegalStateException(
                    "Invalid catalog product");
        }

        if (offer.purchaseRate() == null
                || offer.purchaseRate().signum() <= 0) {

            throw new IllegalStateException(
                    "Invalid supplier purchase rate");
        }

        Set<Integer> minimumQuantities = new HashSet<>();

        if (offer.discountSlabs() != null) {

            for (DirectProductResponse.DiscountSlab slab
                    : offer.discountSlabs()) {

                if (slab == null
                        || slab.minQty() <= 0
                        || slab.percent() == null
                        || slab.percent().signum() < 0
                        || slab.percent().compareTo(
                                BigDecimal.valueOf(100)) > 0
                        || !minimumQuantities.add(slab.minQty())) {

                    throw new IllegalStateException(
                            "Invalid supplier discount rule");
                }
            }
        }

        if (offer.buyQty() < 0
                || offer.freeQty() < 0
                || (offer.freeQty() > 0 && offer.buyQty() == 0)) {

            throw new IllegalStateException(
                    "Invalid free quantity scheme");
        }
    }

    // EXISTING: PRODUCT ENTITY TO DTO

    private DirectProductResponse mapProduct(ProductMaster product) {

        return new DirectProductResponse(
                product.getProductId(),
                product.getProductCode(),
                product.getProductName(),
                product.getPurchaseRate(),
                product.getGstPercent()
        );
    }

    // NEW: SUPPLIER PRODUCT TO DTO

    private DirectProductResponse mapSupplierProduct(
            ProductMaster product,
            CatalogOffer offer) {

        return new DirectProductResponse(
                product.getProductId(),
                product.getProductCode(),
                product.getProductName(),
                offer.purchaseRate(),
                product.getGstPercent(),

                offer.discountSlabs() == null
                        ? List.of()
                        : offer.discountSlabs(),

                offer.buyQty(),
                offer.freeQty()
        );
    }

    // SUPPLIER ENTITY TO DTO

    private DirectSupplierResponse mapSupplier(Companies supplier) {

        return new DirectSupplierResponse(
                supplier.getCompanyId(),
                supplier.getCompanyName()
        );
    }

    // JSON CATALOG STRUCTURE

    public record CatalogOffer(
            Long productId,
            BigDecimal purchaseRate,
            List<DirectProductResponse.DiscountSlab> discountSlabs,
            int buyQty,
            int freeQty
    ) {}
}
package com.deesha.medicine_distribution.dto;

import java.math.BigDecimal;
import java.util.List;

public record DirectProductResponse(

        Long productId,
        String productCode,
        String productName,
        BigDecimal purchaseRate,
        BigDecimal gstPercent,

        // New fields
        List<DiscountSlab> discountSlabs,
        int buyQty,
        int freeQty

) {

    // Existing constructor compatibility
    public DirectProductResponse(
            Long productId,
            String productCode,
            String productName,
            BigDecimal purchaseRate,
            BigDecimal gstPercent
    ) {
        this(
                productId,
                productCode,
                productName,
                purchaseRate,
                gstPercent,
                List.of(),
                0,
                0
        );
    }

    public record DiscountSlab(
            int minQty,
            BigDecimal percent
    ) {}
}
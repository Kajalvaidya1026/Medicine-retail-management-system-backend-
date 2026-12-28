package com.deesha.medicine_distribution.dto;

import java.math.BigDecimal;

public record DirectProductResponse(
        Long productId,
        String productCode,
        String productName,
        BigDecimal purchaseRate,
        BigDecimal gstPercent
) {}
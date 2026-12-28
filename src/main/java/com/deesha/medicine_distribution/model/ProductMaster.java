package com.deesha.medicine_distribution.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.math.BigDecimal;

@Entity
@Immutable
@Table(name = "product_master")
public class ProductMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_code", length = 50, unique = true)
    private String productCode;

    @Column(name = "product_name", nullable = false, length = 150)
    private String productName;

    @Column(name = "purchase_rate", precision = 12, scale = 2)
    private BigDecimal purchaseRate;

    @Column(name = "gst_percent", precision = 5, scale = 2)
    private BigDecimal gstPercent;

    @Column(name = "is_active")
    private Boolean isActive;

    protected ProductMaster() {}

    public Long getProductId() {
        return productId;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getPurchaseRate() {
        return purchaseRate;
    }

    public BigDecimal getGstPercent() {
        return gstPercent;
    }

    public Boolean getIsActive() {
        return isActive;
    }
}
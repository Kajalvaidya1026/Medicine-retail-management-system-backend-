
package com.deesha.medicine_distribution.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "retailer_inventory")
public class RetailerInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_id")
    private Long inventoryId;

    @Column(name = "retailer_id", nullable = false)
    private Integer retailerId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "preferred_supplier_id")
    private Integer preferredSupplierId;

    @Column(name = "available_qty", nullable = false)
    private BigDecimal availableQty;

    @Column(name = "minimum_qty", nullable = false)
    private BigDecimal minimumQty;

    @Column(name = "maximum_qty", nullable = false)
    private BigDecimal maximumQty;

    @Column(name = "reorder_qty", nullable = false)
    private BigDecimal reorderQty;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "updated_by")
    private Long updatedBy;

    public Long getInventoryId() {
        return inventoryId;
    }

    public Integer getRetailerId() {
        return retailerId;
    }

    public void setRetailerId(Integer retailerId) {
        this.retailerId = retailerId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getPreferredSupplierId() {
        return preferredSupplierId;
    }

    public void setPreferredSupplierId(Integer preferredSupplierId) {
        this.preferredSupplierId = preferredSupplierId;
    }

    public BigDecimal getAvailableQty() {
        return availableQty;
    }

    public void setAvailableQty(BigDecimal availableQty) {
        this.availableQty = availableQty;
    }

    public BigDecimal getMinimumQty() {
        return minimumQty;
    }

    public void setMinimumQty(BigDecimal minimumQty) {
        this.minimumQty = minimumQty;
    }

    public BigDecimal getMaximumQty() {
        return maximumQty;
    }

    public void setMaximumQty(BigDecimal maximumQty) {
        this.maximumQty = maximumQty;
    }

    public BigDecimal getReorderQty() {
        return reorderQty;
    }

    public void setReorderQty(BigDecimal reorderQty) {
        this.reorderQty = reorderQty;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }
}

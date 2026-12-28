package com.deesha.medicine_distribution.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase_order_detail")
public class PurchaseOrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PO_DetailID")
    private Long poDetailId;

    @Column(name = "PO_ID", nullable = false)
    private Long poId;

    @Column(name = "ProductID", nullable = false)
    private Long productId;

    // NEW: Quotation Detail Mapping
    @Column(name = "QuotationDetailID")
    private Long quotationDetailId;

    @Column(name = "ProductName", length = 255)
    private String productName;

    @Column(name = "Qty", precision = 18, scale = 3)
    private BigDecimal qty = BigDecimal.ZERO;

    @Column(name = "FreeQty", precision = 18, scale = 3)
    private BigDecimal freeQty = BigDecimal.ZERO;

    @Column(name = "Rate", precision = 18, scale = 2)
    private BigDecimal rate = BigDecimal.ZERO;

    @Column(name = "DiscountPercent", precision = 10, scale = 2)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(name = "DiscountAmount", precision = 18, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "GrossAmount", precision = 18, scale = 2)
    private BigDecimal grossAmount = BigDecimal.ZERO;

    @Column(name = "TaxableAmount", precision = 18, scale = 2)
    private BigDecimal taxableAmount = BigDecimal.ZERO;

    @Column(name = "GSTPercent", precision = 10, scale = 2)
    private BigDecimal gstPercent = BigDecimal.ZERO;

    @Column(name = "TaxAmount", precision = 18, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "Amount", precision = 18, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "IsActive")
    private Boolean isActive = true;

    @Column(name = "IsDeleted")
    private Boolean isDeleted = false;

    @Column(name = "CreatedBy")
    private Long createdBy;

    @Column(name = "CreatedDate", insertable = false, updatable = false)
    private LocalDateTime createdDate;

    // Getters and Setters

    public Long getPoDetailId() {
        return poDetailId;
    }

    public void setPoDetailId(Long poDetailId) {
        this.poDetailId = poDetailId;
    }

    public Long getPoId() {
        return poId;
    }

    public void setPoId(Long poId) {
        this.poId = poId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    // NEW: Getter
    public Long getQuotationDetailId() {
        return quotationDetailId;
    }

    // NEW: Setter
    public void setQuotationDetailId(Long quotationDetailId) {
        this.quotationDetailId = quotationDetailId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getQty() {
        return qty;
    }

    public void setQty(BigDecimal qty) {
        this.qty = qty;
    }

    public BigDecimal getFreeQty() {
        return freeQty;
    }

    public void setFreeQty(BigDecimal freeQty) {
        this.freeQty = freeQty;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getGrossAmount() {
        return grossAmount;
    }

    public void setGrossAmount(BigDecimal grossAmount) {
        this.grossAmount = grossAmount;
    }

    public BigDecimal getTaxableAmount() {
        return taxableAmount;
    }

    public void setTaxableAmount(BigDecimal taxableAmount) {
        this.taxableAmount = taxableAmount;
    }

    public BigDecimal getGstPercent() {
        return gstPercent;
    }

    public void setGstPercent(BigDecimal gstPercent) {
        this.gstPercent = gstPercent;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
}
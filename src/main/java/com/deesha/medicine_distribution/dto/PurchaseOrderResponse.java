package com.deesha.medicine_distribution.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PurchaseOrderResponse {

    private Long poId;
    private String poNo;
    private LocalDateTime poDate;

    private Long quotationId;
    private String quotationNo;

    private Integer supplierId;
    private String supplierName;

    private BigDecimal poGrossAmount;
    private BigDecimal poDiscountAmount;
    private BigDecimal poTaxAmount;
    private BigDecimal poRoundOff;
    private BigDecimal poTotalAmount;

    private String poRemarks;
    private String poStatus;

    private LocalDateTime createdDate;

    private List<PurchaseOrderDetailResponse> details;
    private List<PurchaseOrderTCResponse> termsAndConditions;

    public Long getPoId() {
        return poId;
    }

    public void setPoId(Long poId) {
        this.poId = poId;
    }

    public String getPoNo() {
        return poNo;
    }

    public void setPoNo(String poNo) {
        this.poNo = poNo;
    }

    public LocalDateTime getPoDate() {
        return poDate;
    }

    public void setPoDate(LocalDateTime poDate) {
        this.poDate = poDate;
    }

    public Long getQuotationId() {
        return quotationId;
    }

    public void setQuotationId(Long quotationId) {
        this.quotationId = quotationId;
    }

    public String getQuotationNo() {
        return quotationNo;
    }

    public void setQuotationNo(String quotationNo) {
        this.quotationNo = quotationNo;
    }

    public Integer getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Integer supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public BigDecimal getPoGrossAmount() {
        return poGrossAmount;
    }

    public void setPoGrossAmount(BigDecimal poGrossAmount) {
        this.poGrossAmount = poGrossAmount;
    }

    public BigDecimal getPoDiscountAmount() {
        return poDiscountAmount;
    }

    public void setPoDiscountAmount(BigDecimal poDiscountAmount) {
        this.poDiscountAmount = poDiscountAmount;
    }

    public BigDecimal getPoTaxAmount() {
        return poTaxAmount;
    }

    public void setPoTaxAmount(BigDecimal poTaxAmount) {
        this.poTaxAmount = poTaxAmount;
    }

    public BigDecimal getPoRoundOff() {
        return poRoundOff;
    }

    public void setPoRoundOff(BigDecimal poRoundOff) {
        this.poRoundOff = poRoundOff;
    }

    public BigDecimal getPoTotalAmount() {
        return poTotalAmount;
    }

    public void setPoTotalAmount(BigDecimal poTotalAmount) {
        this.poTotalAmount = poTotalAmount;
    }

    public String getPoRemarks() {
        return poRemarks;
    }

    public void setPoRemarks(String poRemarks) {
        this.poRemarks = poRemarks;
    }

    public String getPoStatus() {
        return poStatus;
    }

    public void setPoStatus(String poStatus) {
        this.poStatus = poStatus;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public List<PurchaseOrderDetailResponse> getDetails() {
        return details;
    }

    public void setDetails(
            List<PurchaseOrderDetailResponse> details) {
        this.details = details;
    }

    public List<PurchaseOrderTCResponse> getTermsAndConditions() {
        return termsAndConditions;
    }

    public void setTermsAndConditions(
            List<PurchaseOrderTCResponse> termsAndConditions) {
        this.termsAndConditions = termsAndConditions;
    }

    // Purchase Order Details

    public static class PurchaseOrderDetailResponse {

        private Long poDetailId;
        private Long productId;

        // NEW FIELD
        private Long quotationDetailId;

        private String productName;

        private BigDecimal qty;
        private BigDecimal freeQty;
        private BigDecimal rate;

        private BigDecimal discountPercent;
        private BigDecimal discountAmount;

        private BigDecimal grossAmount;
        private BigDecimal taxableAmount;

        private BigDecimal gstPercent;
        private BigDecimal taxAmount;
        private BigDecimal amount;

        public Long getPoDetailId() {
            return poDetailId;
        }

        public void setPoDetailId(Long poDetailId) {
            this.poDetailId = poDetailId;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        // NEW GETTER
        public Long getQuotationDetailId() {
            return quotationDetailId;
        }

        // NEW SETTER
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
    }

    // Purchase Order Terms and Conditions

    public static class PurchaseOrderTCResponse {

        private Long poTcId;
        private Integer tcNo;
        private String tcDescription;

        public Long getPoTcId() {
            return poTcId;
        }

        public void setPoTcId(Long poTcId) {
            this.poTcId = poTcId;
        }

        public Integer getTcNo() {
            return tcNo;
        }

        public void setTcNo(Integer tcNo) {
            this.tcNo = tcNo;
        }

        public String getTcDescription() {
            return tcDescription;
        }

        public void setTcDescription(String tcDescription) {
            this.tcDescription = tcDescription;
        }
    }
}
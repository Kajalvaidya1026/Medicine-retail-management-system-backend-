
package com.deesha.medicine_distribution.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase_order_master")
public class PurchaseOrderMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PO_ID")
    private Long poId;

    @Column(name = "PO_No", nullable = false, unique = true, length = 50)
    private String poNo;

    @Column(name = "PO_Date", nullable = false)
    private LocalDateTime poDate;

    @Column(name = "SupplierID", nullable = false)
    private Integer supplierId;

    @Column(name = "SupplierName", length = 255)
    private String supplierName;

    @Column(name = "QuotationID")
    private Long quotationId;

    @Column(name = "QuotationNo", length = 50)
    private String quotationNo;

    @Column(name = "PO_GrossAmount", precision = 18, scale = 2)
    private BigDecimal poGrossAmount = BigDecimal.ZERO;

    @Column(name = "PO_DiscountAmount", precision = 18, scale = 2)
    private BigDecimal poDiscountAmount = BigDecimal.ZERO;

    @Column(name = "PO_TaxAmount", precision = 18, scale = 2)
    private BigDecimal poTaxAmount = BigDecimal.ZERO;

    @Column(name = "PO_RoundOff", precision = 18, scale = 2)
    private BigDecimal poRoundOff = BigDecimal.ZERO;

    @Column(name = "PO_TotalAmount", precision = 18, scale = 2)
    private BigDecimal poTotalAmount = BigDecimal.ZERO;

    @Column(name = "PO_Remarks", columnDefinition = "TEXT")
    private String poRemarks;

    @Column(name = "po_status",
            columnDefinition = "ENUM('Draft','Submitted','Partially_Received','Received','Cancelled')")
    private String poStatus = "Draft";

    @Column(name = "IsActive")
    private Boolean isActive = true;

    @Column(name = "IsDeleted")
    private Boolean isDeleted = false;

    @Column(name = "CreatedBy")
    private Long createdBy;

    @Column(name = "CreatedDate", insertable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "UpdatedBy")
    private Long updatedBy;

    @Column(name = "UpdatedDate")
    private LocalDateTime updatedDate;

    @Column(name = "DeletedBy")
    private Long deletedBy;

    @Column(name = "DeletedDate")
    private LocalDateTime deletedDate;

    @Column(name = "Approval_Status", length = 20)
    private String approvalStatus;

    @Column(name = "PO_Source", length = 20)
    private String poSource;

    @Column(name = "ApprovedBy")
    private Long approvedBy;

    @Column(name = "ApprovedDate")
    private LocalDateTime approvedDate;

    @Column(name = "ApprovalRemarks", length = 500)
    private String approvalRemarks;

    @Column(name = "RetailerID")
    private Integer retailerId;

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

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }

    public Long getDeletedBy() {
        return deletedBy;
    }

    public void setDeletedBy(Long deletedBy) {
        this.deletedBy = deletedBy;
    }

    public LocalDateTime getDeletedDate() {
        return deletedDate;
    }

    public void setDeletedDate(LocalDateTime deletedDate) {
        this.deletedDate = deletedDate;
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

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getPoSource() {
        return poSource;
    }

    public void setPoSource(String poSource) {
        this.poSource = poSource;
    }

    public Long getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Long approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getApprovedDate() {
        return approvedDate;
    }

    public void setApprovedDate(LocalDateTime approvedDate) {
        this.approvedDate = approvedDate;
    }

    public String getApprovalRemarks() {
        return approvalRemarks;
    }

    public void setApprovalRemarks(String approvalRemarks) {
        this.approvalRemarks = approvalRemarks;
    }

    public Integer getRetailerId() {
    return retailerId;
    }

    public void setRetailerId(Integer retailerId) {
    this.retailerId = retailerId;
    }
}

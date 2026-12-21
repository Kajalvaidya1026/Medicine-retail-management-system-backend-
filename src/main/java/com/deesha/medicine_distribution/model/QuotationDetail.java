
package com.deesha.medicine_distribution.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "quotation_detail")
public class QuotationDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "QuotationDetailID")
    private Long quotationDetailId;

    @Column(name = "QuotationID", nullable = false)
    private Long quotationId;

    @Column(name = "ProductID", nullable = false)
    private Long productId;

    @Column(name = "ProductCode")
    private String productCode;

    @Column(name = "ProductName")
    private String productName;

    @Column(name = "GenericName")
    private String genericName;

    @Column(name = "ManufacturerName")
    private String manufacturerName;

    @Column(name = "BatchNo")
    private String batchNo;

    @Column(name = "MfgDate")
    private LocalDate mfgDate;

    @Column(name = "ExpiryDate")
    private LocalDate expiryDate;

    @Column(name = "HSNCode")
    private String hsnCode;

    @Column(name = "PackingType")
    private String packingType;

    @Column(name = "PackSize")
    private String packSize;

    @Column(name = "UOM")
    private String uom;

    @Column(name = "Quantity", precision = 18, scale = 3)
    private BigDecimal quantity;

    @Column(name = "FreeQuantity", precision = 18, scale = 3)
    private BigDecimal freeQuantity;

    @Column(name = "PurchaseRate", precision = 18, scale = 2)
    private BigDecimal purchaseRate;

    @Column(name = "MRP", precision = 18, scale = 2)
    private BigDecimal mrp;

    @Column(name = "Rate", precision = 18, scale = 2)
    private BigDecimal rate;

    @Column(name = "DiscountPercent", precision = 10, scale = 2)
    private BigDecimal discountPercent;

    @Column(name = "DiscountAmount", precision = 18, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "SchemeType")
    private String schemeType;

    @Column(name = "SchemeValue")
    private String schemeValue;

    @Column(name = "GrossAmount", precision = 18, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "TaxableAmount", precision = 18, scale = 2)
    private BigDecimal taxableAmount;

    @Column(name = "GSTPercent", precision = 10, scale = 2)
    private BigDecimal gstPercent;

    @Column(name = "TaxAmount", precision = 18, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "NetAmount", precision = 18, scale = 2)
    private BigDecimal netAmount;

    @Column(name = "Remarks", length = 500)
    private String remarks;

    @Column(name = "IsActive")
    private Boolean isActive = true;

    @Column(name = "IsDeleted")
    private Boolean isDeleted = false;

    @Column(name = "CreatedBy")
    private Long createdBy;

    @Column(name = "CreatedDate", insertable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "ModifiedBy")
    private Long modifiedBy;

    @Column(name = "ModifiedDate")
    private LocalDateTime modifiedDate;

    @Column(name = "DeletedBy")
    private Long deletedBy;

    @Column(name = "DeletedDate")
    private LocalDateTime deletedDate;

    public Long getQuotationDetailId() { return quotationDetailId; }
    public void setQuotationDetailId(Long quotationDetailId) { this.quotationDetailId = quotationDetailId; }

    public Long getQuotationId() { return quotationId; }
    public void setQuotationId(Long quotationId) { this.quotationId = quotationId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getGenericName() { return genericName; }
    public void setGenericName(String genericName) { this.genericName = genericName; }

    public String getManufacturerName() { return manufacturerName; }
    public void setManufacturerName(String manufacturerName) { this.manufacturerName = manufacturerName; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public LocalDate getMfgDate() { return mfgDate; }
    public void setMfgDate(LocalDate mfgDate) { this.mfgDate = mfgDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public String getHsnCode() { return hsnCode; }
    public void setHsnCode(String hsnCode) { this.hsnCode = hsnCode; }

    public String getPackingType() { return packingType; }
    public void setPackingType(String packingType) { this.packingType = packingType; }

    public String getPackSize() { return packSize; }
    public void setPackSize(String packSize) { this.packSize = packSize; }

    public String getUom() { return uom; }
    public void setUom(String uom) { this.uom = uom; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public BigDecimal getFreeQuantity() { return freeQuantity; }
    public void setFreeQuantity(BigDecimal freeQuantity) { this.freeQuantity = freeQuantity; }

    public BigDecimal getPurchaseRate() { return purchaseRate; }
    public void setPurchaseRate(BigDecimal purchaseRate) { this.purchaseRate = purchaseRate; }

    public BigDecimal getMrp() { return mrp; }
    public void setMrp(BigDecimal mrp) { this.mrp = mrp; }

    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }

    public BigDecimal getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; }

    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }

    public String getSchemeType() { return schemeType; }
    public void setSchemeType(String schemeType) { this.schemeType = schemeType; }

    public String getSchemeValue() { return schemeValue; }
    public void setSchemeValue(String schemeValue) { this.schemeValue = schemeValue; }

    public BigDecimal getGrossAmount() { return grossAmount; }
    public void setGrossAmount(BigDecimal grossAmount) { this.grossAmount = grossAmount; }

    public BigDecimal getTaxableAmount() { return taxableAmount; }
    public void setTaxableAmount(BigDecimal taxableAmount) { this.taxableAmount = taxableAmount; }

    public BigDecimal getGstPercent() { return gstPercent; }
    public void setGstPercent(BigDecimal gstPercent) { this.gstPercent = gstPercent; }

    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }

    public BigDecimal getNetAmount() { return netAmount; }
    public void setNetAmount(BigDecimal netAmount) { this.netAmount = netAmount; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedDate() { return createdDate; }

    public Long getModifiedBy() { return modifiedBy; }
    public void setModifiedBy(Long modifiedBy) { this.modifiedBy = modifiedBy; }

    public LocalDateTime getModifiedDate() { return modifiedDate; }
    public void setModifiedDate(LocalDateTime modifiedDate) { this.modifiedDate = modifiedDate; }

    public Long getDeletedBy() { return deletedBy; }
    public void setDeletedBy(Long deletedBy) { this.deletedBy = deletedBy; }

    public LocalDateTime getDeletedDate() { return deletedDate; }
    public void setDeletedDate(LocalDateTime deletedDate) { this.deletedDate = deletedDate; }
}

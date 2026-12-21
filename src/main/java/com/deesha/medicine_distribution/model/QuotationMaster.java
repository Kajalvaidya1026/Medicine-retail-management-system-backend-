
package com.deesha.medicine_distribution.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "quotation_master")
public class QuotationMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "QuotationID")
    private Long quotationId;

    @Column(name = "QuotationNo", nullable = false, length = 50)
    private String quotationNo;

    @Column(name = "QuotationDate", nullable = false)
    private LocalDateTime quotationDate;

    @Column(name = "CustomerID")
    private Long customerId;

    @Column(name = "DistributorID")
    private Integer distributorId;

    @Column(name = "RetailerID")
    private Integer retailerId;

    @Column(name = "CustomerCode")
    private String customerCode;

    @Column(name = "CustomerName")
    private String customerName;

    @Column(name = "ContactPerson")
    private String contactPerson;

    @Column(name = "MobileNo")
    private String mobileNo;

    @Column(name = "EmailID")
    private String emailId;

    @Column(name = "BillingAddress")
    private String billingAddress;

    @Column(name = "ShippingAddress")
    private String shippingAddress;

    @Column(name = "DoctorReference")
    private String doctorReference;

    @Column(name = "ValidTillDate")
    private LocalDate validTillDate;

    @Column(name = "TotalGrossAmount", precision = 18, scale = 2)
    private BigDecimal totalGrossAmount;

    @Column(name = "TotalDiscountAmount", precision = 18, scale = 2)
    private BigDecimal totalDiscountAmount;

    @Column(name = "TotalTaxAmount", precision = 18, scale = 2)
    private BigDecimal totalTaxAmount;

    @Column(name = "RoundOffAmount", precision = 18, scale = 2)
    private BigDecimal roundOffAmount;

    @Column(name = "NetAmount", precision = 18, scale = 2)
    private BigDecimal netAmount;

    @Column(name = "CurrencyCode")
    private String currencyCode;

    @Column(name = "Remarks")
    private String remarks;

    @Column(name = "Status")
    private String status;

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

    public Long getQuotationId() { return quotationId; }
    public void setQuotationId(Long quotationId) { this.quotationId = quotationId; }

    public String getQuotationNo() { return quotationNo; }
    public void setQuotationNo(String quotationNo) { this.quotationNo = quotationNo; }

    public LocalDateTime getQuotationDate() { return quotationDate; }
    public void setQuotationDate(LocalDateTime quotationDate) { this.quotationDate = quotationDate; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Integer getDistributorId() { return distributorId; }
    public void setDistributorId(Integer distributorId) { this.distributorId = distributorId; }

    public Integer getRetailerId() { return retailerId; }
    public void setRetailerId(Integer retailerId) { this.retailerId = retailerId; }

    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getMobileNo() { return mobileNo; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }

    public String getEmailId() { return emailId; }
    public void setEmailId(String emailId) { this.emailId = emailId; }

    public String getBillingAddress() { return billingAddress; }
    public void setBillingAddress(String billingAddress) { this.billingAddress = billingAddress; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getDoctorReference() { return doctorReference; }
    public void setDoctorReference(String doctorReference) { this.doctorReference = doctorReference; }

    public LocalDate getValidTillDate() { return validTillDate; }
    public void setValidTillDate(LocalDate validTillDate) { this.validTillDate = validTillDate; }

    public BigDecimal getTotalGrossAmount() { return totalGrossAmount; }
    public void setTotalGrossAmount(BigDecimal totalGrossAmount) { this.totalGrossAmount = totalGrossAmount; }

    public BigDecimal getTotalDiscountAmount() { return totalDiscountAmount; }
    public void setTotalDiscountAmount(BigDecimal totalDiscountAmount) { this.totalDiscountAmount = totalDiscountAmount; }

    public BigDecimal getTotalTaxAmount() { return totalTaxAmount; }
    public void setTotalTaxAmount(BigDecimal totalTaxAmount) { this.totalTaxAmount = totalTaxAmount; }

    public BigDecimal getRoundOffAmount() { return roundOffAmount; }
    public void setRoundOffAmount(BigDecimal roundOffAmount) { this.roundOffAmount = roundOffAmount; }

    public BigDecimal getNetAmount() { return netAmount; }
    public void setNetAmount(BigDecimal netAmount) { this.netAmount = netAmount; }

    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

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

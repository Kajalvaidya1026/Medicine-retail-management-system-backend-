
package com.deesha.medicine_distribution.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase_order_tc")
public class PurchaseOrderTC {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PO_TC_ID")
    private Long poTcId;

    @Column(name = "PO_ID", nullable = false)
    private Long poId;

    @Column(name = "TC_No")
    private Integer tcNo;

    @Column(name = "TC_Description", columnDefinition = "TEXT")
    private String tcDescription;

    @Column(name = "CreatedBy")
    private Long createdBy;

    @Column(name = "CreatedDate", insertable = false, updatable = false)
    private LocalDateTime createdDate;

    // Getters and Setters

    public Long getPoTcId() {
        return poTcId;
    }

    public void setPoTcId(Long poTcId) {
        this.poTcId = poTcId;
    }

    public Long getPoId() {
        return poId;
    }

    public void setPoId(Long poId) {
        this.poId = poId;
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

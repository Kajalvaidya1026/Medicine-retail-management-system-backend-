package com.deesha.medicine_distribution.repository;

import com.deesha.medicine_distribution.model.PurchaseOrderMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface PurchaseOrderMasterRepository
        extends JpaRepository<PurchaseOrderMaster, Long> {

    @Query("""
        SELECT p
        FROM PurchaseOrderMaster p
        WHERE p.retailerId = :retailerId
          AND p.supplierId = :supplierId
          AND p.poSource = 'AUTO'
          AND p.approvalStatus = 'Pending'
          AND p.poStatus = 'Draft'
          AND p.isActive = true
          AND p.isDeleted = false
        """)
    Optional<PurchaseOrderMaster> findPendingAutomaticPO(
            @Param("retailerId") Integer retailerId,
            @Param("supplierId") Integer supplierId);

    @Query("""
    SELECT p
    FROM PurchaseOrderMaster p
    WHERE p.retailerId = :retailerId
      AND p.approvalStatus = 'Pending'
      AND p.isActive = true
      AND p.isDeleted = false
    ORDER BY p.poDate DESC
    """)
List<PurchaseOrderMaster> findPendingPOsForAdmin(
        @Param("retailerId") Integer retailerId);
}
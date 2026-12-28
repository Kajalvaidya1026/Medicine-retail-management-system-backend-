package com.deesha.medicine_distribution.repository;

import com.deesha.medicine_distribution.model.PurchaseOrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PurchaseOrderDetailRepository extends JpaRepository<PurchaseOrderDetail, Long> {
    List<PurchaseOrderDetail> findByPoId(Long poId);

    @Query("""
        SELECT COALESCE(SUM(d.qty), 0)
        FROM PurchaseOrderDetail d, PurchaseOrderMaster m
        WHERE d.poId = m.poId
          AND d.quotationDetailId = :quotationDetailId
          AND d.isActive = true AND d.isDeleted = false
          AND m.isActive = true AND m.isDeleted = false
          AND m.poStatus IN ('Submitted', 'Partially_Received', 'Received')
        """)
    BigDecimal getOrderedQuantity(@Param("quotationDetailId") Long quotationDetailId);
}

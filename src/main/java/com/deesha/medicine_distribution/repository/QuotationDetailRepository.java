package com.deesha.medicine_distribution.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.deesha.medicine_distribution.model.QuotationDetail;

@Repository
public interface QuotationDetailRepository
        extends JpaRepository<QuotationDetail, Long> {

    // Existing Method
    List<QuotationDetail> findByQuotationId(Long quotationId);

    // NEW: Lock quotation detail for quantity validation
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT q FROM QuotationDetail q
        WHERE q.quotationDetailId = :quotationDetailId
        """)
    Optional<QuotationDetail> findByIdForUpdate(
        @Param("quotationDetailId") Long quotationDetailId
    );
}
package com.deesha.medicine_distribution.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deesha.medicine_distribution.model.QuotationDetail;

@Repository
public interface QuotationDetailRepository extends JpaRepository<QuotationDetail, Long> {

    List<QuotationDetail> findByQuotationId(Long quotationId);

}
package com.deesha.medicine_distribution.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deesha.medicine_distribution.model.QuotationMaster;

@Repository
public interface QuotationMasterRepository extends JpaRepository<QuotationMaster, Long> {

    Optional<QuotationMaster> findByQuotationNo(String quotationNo);

}
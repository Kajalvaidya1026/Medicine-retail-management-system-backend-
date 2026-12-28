package com.deesha.medicine_distribution.repository;

import com.deesha.medicine_distribution.model.Companies;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompaniesRepository
        extends JpaRepository<Companies, Integer> {

    // GET ALL ACTIVE SUPPLIERS

    @Query("""
        SELECT c FROM Companies c
        JOIN c.enterpriseType e
        WHERE c.deletedAt IS NULL
        AND e.isActive = true
        AND LOWER(TRIM(e.enterpriseType)) = 'supplier'
        ORDER BY c.companyName ASC, c.companyId ASC
        """)
    List<Companies> findActiveSuppliers();

    // GET ACTIVE SUPPLIER BY ID

    @Query("""
        SELECT c FROM Companies c
        JOIN c.enterpriseType e
        WHERE c.companyId = :id
        AND c.deletedAt IS NULL
        AND e.isActive = true
        AND LOWER(TRIM(e.enterpriseType)) = 'supplier'
        """)
    Optional<Companies> findActiveSupplierById(
            @Param("id") Integer id);
}
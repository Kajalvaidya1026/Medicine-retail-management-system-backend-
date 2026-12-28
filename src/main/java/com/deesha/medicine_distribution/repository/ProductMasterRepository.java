package com.deesha.medicine_distribution.repository;

import com.deesha.medicine_distribution.model.ProductMaster;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductMasterRepository
        extends JpaRepository<ProductMaster, Long> {

    @Query("""
        SELECT p FROM ProductMaster p
        WHERE p.isActive = true
        AND (
            :search = ''
            OR LOCATE(LOWER(:search), LOWER(p.productName)) > 0
            OR LOCATE(
                LOWER(:search),
                LOWER(COALESCE(p.productCode, ''))
            ) > 0
        )
        ORDER BY p.productName ASC, p.productId ASC
        """)
    List<ProductMaster> searchActive(
            @Param("search") String search);

    Optional<ProductMaster> findByProductIdAndIsActiveTrue(
            Long productId);
}
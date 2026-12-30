package com.deesha.medicine_distribution.repository;

import com.deesha.medicine_distribution.model.RetailerInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RetailerInventoryRepository
        extends JpaRepository<RetailerInventory, Long> {

    List<RetailerInventory> findByRetailerId(Integer retailerId);

    @Query("""
            SELECT i
            FROM RetailerInventory i
            WHERE i.retailerId = :retailerId
            AND i.availableQty <= i.minimumQty
            """)
    List<RetailerInventory> findLowStockByRetailerId(
            @Param("retailerId") Integer retailerId);
}
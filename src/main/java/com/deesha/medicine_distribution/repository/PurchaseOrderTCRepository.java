
package com.deesha.medicine_distribution.repository;

import com.deesha.medicine_distribution.model.PurchaseOrderTC;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderTCRepository
        extends JpaRepository<PurchaseOrderTC, Long> {

    List<PurchaseOrderTC> findByPoId(Long poId);

}

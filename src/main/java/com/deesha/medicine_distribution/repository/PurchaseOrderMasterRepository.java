


package com.deesha.medicine_distribution.repository;

import com.deesha.medicine_distribution.model.PurchaseOrderMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseOrderMasterRepository
        extends JpaRepository<PurchaseOrderMaster, Long> {

}

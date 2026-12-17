
package com.deesha.medicine_distribution.repository;

import com.deesha.medicine_distribution.model.PurchaseOrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderDetailRepository
        extends JpaRepository<PurchaseOrderDetail, Long> {

    List<PurchaseOrderDetail> findByPoId(Long poId);

}

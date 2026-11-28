package com.ekabotdev.techsupply.stockmovement.repository;

import com.ekabotdev.techsupply.stockmovement.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    @EntityGraph(attributePaths = {"inventory", "inventory.product", "performedBy"})
    Page<StockMovement> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"inventory", "inventory.product", "performedBy"})
    Page<StockMovement> findAllByInventory_Product_IdOrderByCreatedAtDesc(Long productId, Pageable pageable);
}

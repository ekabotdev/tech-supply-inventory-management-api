package com.ekabotdev.techsupply.dashboard.repository;

import com.ekabotdev.techsupply.category.entity.CategoryStatus;
import com.ekabotdev.techsupply.dashboard.dto.RecentStockMovement;
import com.ekabotdev.techsupply.product.entity.ProductStatus;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class DashboardRepository {

    private final EntityManager manager;

    public long countActiveProducts() {
        return manager.createQuery("SELECT COUNT(p) from Product p " +
                        "where p.status = :status", Long.class)
                .setParameter("status", ProductStatus.ACTIVE)
                .getSingleResult();
    }

    public long countActiveCategories() {
        return manager.createQuery
                ("SELECT COUNT(c) FROM Category c WHERE c.categoryStatus" +
                        " = :status", Long.class)
                .setParameter("status", CategoryStatus.ACTIVE)
                .getSingleResult();
    }

    public long getTotalInventoryUnits() {

        return manager.createQuery("SELECT COALESCE(SUM(i.quantityOnHand),0) FROM " +
                        "Inventory i WHERE i.product.status = :status", Long.class)
                .setParameter("status",ProductStatus.ACTIVE)
                .getSingleResult();
    }

    public long countLowStockProducts() {
        return manager.createQuery("SELECT COUNT(i) FROM Inventory i WHERE" +
                        " i.quantityOnHand > 0 AND i.quantityOnHand " +
                        "<= i.reorderLevel AND i.product.status = :status", Long.class)
                .setParameter("status",ProductStatus.ACTIVE)
                .getSingleResult();
    }

    public long countOutOfStockProducts() {
        return manager.createQuery("SELECT COUNT(i) FROM Inventory i" +
                        " WHERE i.quantityOnHand = 0 " +
                        "AND i.product.status = :status", Long.class)
                .setParameter("status", ProductStatus.ACTIVE)
                .getSingleResult();
    }

    public List<RecentStockMovement> getRecentStockMovements() {

        return manager.createQuery(""" 
          SELECT NEW com.ekabotdev.techsupply.dashboard.dto.RecentStockMovement(
                m.id,
                m.inventory.product.name,
                m.movementType,
                m.quantity,
                m.previousQuantity,
                m.newQuantity,
                m.performedBy.username,
                m.createdAt
            )
          FROM StockMovement m
          ORDER BY m.createdAt DESC""", RecentStockMovement.class)
                .setMaxResults(5)
                .getResultList();
    }
}

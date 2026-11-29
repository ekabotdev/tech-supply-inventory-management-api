package com.ekabotdev.techsupply.dashboard.dto;

import com.ekabotdev.techsupply.stockmovement.entity.StockMovementType;

import java.time.LocalDateTime;

public record RecentStockMovement(

        Long id,
        String productName,
        StockMovementType movementType,
        int quantity,
        int previousQuantity,
        int newQuantity,
        String performedBy,
        LocalDateTime createdAt
) {
}

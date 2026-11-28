package com.ekabotdev.techsupply.stockmovement.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StockMovementHistory(

        Long id,
        Long inventoryId,
        Long productId,
        String productName,
        String sku,
        String movementType,
        int quantity,
        int previousQuantity,
        int newQuantity,
        String reason,
        Long performedByUserId,
        LocalDateTime createdAt
) {
}

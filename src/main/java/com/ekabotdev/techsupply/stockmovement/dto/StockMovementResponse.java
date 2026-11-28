package com.ekabotdev.techsupply.stockmovement.dto;

public record StockMovementResponse(

        Long id,
        Long inventoryId,
        String movementType,
        int quantity,
        int previousQuantity,
        int newQuantity,
        String reason,
        Long userId
) {
}

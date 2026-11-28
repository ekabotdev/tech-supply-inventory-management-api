package com.ekabotdev.techsupply.inventory.dto;

public record InventoryResponse(

        Long id,
        Long productId,
        String productName,
        String sku,
        int quantityOnHand,
        int reorderLevel
) {
}

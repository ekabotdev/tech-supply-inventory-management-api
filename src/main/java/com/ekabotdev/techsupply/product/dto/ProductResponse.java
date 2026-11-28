package com.ekabotdev.techsupply.product.dto;

import com.ekabotdev.techsupply.product.entity.ProductStatus;

public record ProductResponse(
        Long id,
        String name,
        String sku,
        String description,
        Long categoryId,
        ProductStatus status,
        String categoryName
) {
}

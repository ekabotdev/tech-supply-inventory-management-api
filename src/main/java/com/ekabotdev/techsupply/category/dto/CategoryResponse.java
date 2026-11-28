package com.ekabotdev.techsupply.category.dto;

import com.ekabotdev.techsupply.category.entity.CategoryStatus;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        CategoryStatus status
) {
}

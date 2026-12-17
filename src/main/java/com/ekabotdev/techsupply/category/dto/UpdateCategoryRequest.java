package com.ekabotdev.techsupply.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
        @NotBlank
        @Size(min = 3,max = 100)
        String name,

        String description
) {
}

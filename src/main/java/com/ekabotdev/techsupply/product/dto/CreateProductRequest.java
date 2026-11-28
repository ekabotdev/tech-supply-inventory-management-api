package com.ekabotdev.techsupply.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(

        @NotBlank
        @Size(min = 3, max = 100)
        String name,

        @NotBlank
        @Size(min = 5, max = 100)
        String sku,

        String description,

        @NotNull
        Long categoryId
) {
}

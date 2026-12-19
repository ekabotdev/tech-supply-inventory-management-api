package com.ekabotdev.techsupply.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductSuggestionRequest(

        @NotBlank(message = "Product description is required")
        @Size(max = 1000, message = "Description cannot exceed 1000 characters")
        String description

) {
}

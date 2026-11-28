package com.ekabotdev.techsupply.stockmovement.dto;

import com.ekabotdev.techsupply.stockmovement.entity.StockMovementType;
import jakarta.validation.constraints.*;

public record StockMovementRequest(

        @NotNull(message = "Product id is required")
        @Positive (message = "product id cannot be a negative or a zero")
        Long productId,

        @NotNull(message = "Movement type is required")
        StockMovementType movementType,

        @Min(value = 1, message = "Must be at least 1" )
        int quantity,

        @NotBlank(message = "Reason is required")
        @Size(max = 100, message = "Reason cannot exceed 100 characters")
        String reason
) { }

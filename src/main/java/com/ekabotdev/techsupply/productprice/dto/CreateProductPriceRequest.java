package com.ekabotdev.techsupply.productprice.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateProductPriceRequest(

        @NotNull
        Long productId,


        @NotNull
        @DecimalMin("0.01")
        BigDecimal amount
) {
}

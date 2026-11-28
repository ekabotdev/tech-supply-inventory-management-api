package com.ekabotdev.techsupply.productprice.dto;

import java.math.BigDecimal;

public record ProductPriceResponse(
        Long id,
        Long product_id,
        BigDecimal amount
) {
}

package com.ekabotdev.techsupply.productprice.controller;

import com.ekabotdev.techsupply.productprice.dto.CreateProductPriceRequest;
import com.ekabotdev.techsupply.productprice.dto.ProductPriceResponse;
import com.ekabotdev.techsupply.productprice.service.ProductPriceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProductPriceController {

    private final ProductPriceService productPriceService;

    @PostMapping("/product-prices")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ProductPriceResponse> createProductPrice(@Valid @RequestBody CreateProductPriceRequest request ) {

        ProductPriceResponse response = productPriceService.createProductPrice(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/products/{productId}/price")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<ProductPriceResponse> getCurrentPrice(@PathVariable Long productId) {
        ProductPriceResponse response = productPriceService.getCurrentPrice(productId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/products/{productId}/price-history")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<List<ProductPriceResponse>> getPriceHistory(@PathVariable Long productId) {

        return ResponseEntity.ok(productPriceService.getPriceHistory(productId));
    }
}

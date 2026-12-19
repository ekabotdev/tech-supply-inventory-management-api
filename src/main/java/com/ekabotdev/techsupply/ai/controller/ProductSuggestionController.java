package com.ekabotdev.techsupply.ai.controller;

import com.ekabotdev.techsupply.ai.dto.ProductSuggestionRequest;
import com.ekabotdev.techsupply.ai.dto.ProductSuggestionResponse;
import com.ekabotdev.techsupply.ai.service.ProductSuggestionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
public class ProductSuggestionController {

    private final ProductSuggestionService productSuggestionService;

    public ProductSuggestionController(
            ProductSuggestionService productSuggestionService
    ) {
        this.productSuggestionService = productSuggestionService;
    }

    @PostMapping("/product-suggestions")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProductSuggestionResponse> suggestProduct(
            @Valid @RequestBody ProductSuggestionRequest request
    ) {
        ProductSuggestionResponse response =
                productSuggestionService.suggestProduct(request);

        return ResponseEntity.ok(response);
    }
}

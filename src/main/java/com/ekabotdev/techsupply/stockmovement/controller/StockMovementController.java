package com.ekabotdev.techsupply.stockmovement.controller;

import com.ekabotdev.techsupply.stockmovement.dto.StockMovementHistory;
import com.ekabotdev.techsupply.stockmovement.dto.StockMovementRequest;
import com.ekabotdev.techsupply.stockmovement.dto.StockMovementResponse;
import com.ekabotdev.techsupply.stockmovement.service.StockMovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    @PostMapping("/stock-movements")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<StockMovementResponse> createStockMovement
            (@Valid @RequestBody StockMovementRequest request){

        StockMovementResponse response = stockMovementService.createStockMovement(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/stock-movements")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<Page<StockMovementHistory>> getAllStockMovementHistory(Pageable pageable){
        return ResponseEntity.ok(stockMovementService.getAllStockMovementHistory(pageable));
    }

    @GetMapping("/stock-movements/{movementId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<StockMovementHistory> getStockMovementHistory(@PathVariable Long movementId){
        return ResponseEntity.ok(stockMovementService.getStockMovementHistoryById(movementId));
    }

    @GetMapping("/products/{productId}/stock-movements")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<Page<StockMovementHistory>> getAllMovementsByProductId
            (Pageable pageable, @PathVariable Long productId){

        return ResponseEntity.ok(stockMovementService.getAllMovementsByProductId(pageable, productId));
    }
}

package com.ekabotdev.techsupply.inventory.controller;

import com.ekabotdev.techsupply.inventory.dto.InventoryResponse;
import com.ekabotdev.techsupply.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;


    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<Page<InventoryResponse>> getAllInventory(Pageable pageable) {

       return ResponseEntity.ok().body(inventoryService.getAllInventory(pageable));
    }

    @GetMapping("/{productId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<InventoryResponse> getInventoryByProductId(@PathVariable Long productId) {

        return ResponseEntity.ok().body(inventoryService.getInventoryByProductId(productId));
    }
}

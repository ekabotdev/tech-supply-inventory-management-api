package com.ekabotdev.techsupply.inventory.service;

import com.ekabotdev.techsupply.inventory.dto.InventoryResponse;
import com.ekabotdev.techsupply.inventory.entity.Inventory;
import com.ekabotdev.techsupply.inventory.exception.InventoryNotFoundException;
import com.ekabotdev.techsupply.inventory.repository.InventoryRepository;
import com.ekabotdev.techsupply.product.entity.Product;
import com.ekabotdev.techsupply.product.exception.ProductNotFoundException;
import com.ekabotdev.techsupply.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;


    @Transactional(readOnly = true)
    public Page<InventoryResponse> getAllInventory(Pageable pageable) {

        return inventoryRepository.findAll(pageable)
                .map(this::toInventoryResponse);
    }

    private InventoryResponse toInventoryResponse(Inventory inventory) {

        return new InventoryResponse(
                inventory.getId(),
                inventory.getProduct().getId(),
                inventory.getProduct().getName(),
                inventory.getProduct().getSku(),
                inventory.getQuantityOnHand(),
                inventory.getReorderLevel()
        );
    }


    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductId(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product with id " + productId + " not found");
        }

        Inventory inventory = inventoryRepository.findByProductId(productId).orElseThrow(()
                -> new InventoryNotFoundException("Inventory for product id " + productId + " not found"));

        return toInventoryResponse(inventory);

    }
}

package com.ekabotdev.techsupply.unit.inventory;

import com.ekabotdev.techsupply.inventory.dto.InventoryResponse;
import com.ekabotdev.techsupply.inventory.entity.Inventory;
import com.ekabotdev.techsupply.inventory.exception.InventoryNotFoundException;
import com.ekabotdev.techsupply.inventory.repository.InventoryRepository;
import com.ekabotdev.techsupply.inventory.service.InventoryService;
import com.ekabotdev.techsupply.product.entity.Product;
import com.ekabotdev.techsupply.product.exception.ProductNotFoundException;
import com.ekabotdev.techsupply.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InventoryUnitTests {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private InventoryService inventoryService;


    @Test
    void getAllInventory_shouldReturnAllInventory() {

        Pageable pageable = PageRequest.of(0, 10);

        Product product = new Product();
        product.setId(1L);
        product.setName("think pad t14");
        product.setSku("KDDD_256");

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProduct(product);
        inventory.setQuantityOnHand(0);
        inventory.setReorderLevel(0);

        Page<Inventory> inventories = new PageImpl<>(List.of(inventory));
        when(inventoryRepository.findAll(pageable)).thenReturn(inventories);

        Page<InventoryResponse> response = inventoryService.getAllInventory(pageable);

        assertThat(response.getContent())
                .usingRecursiveComparison()
                .isEqualTo( List.of(new InventoryResponse(
                        1L,
                        1L,
                        "think pad t14",
                        "KDDD_256",
                        0,
                        0

                )));

        verify(inventoryRepository).findAll(pageable);
        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getTotalPages()).isEqualTo(1);
        assertThat(response.getNumber()).isEqualTo(0);

    }


    @Test
    void getInventoryByProductId_shouldThrowExceptionProductDoesNotExist() {

        when(productRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> inventoryService.getInventoryByProductId(1L))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository).existsById(1L);
        verify(inventoryRepository, never()).findByProductId(1L);

    }

    @Test
    void getInventoryByProductId_shouldThrowExceptionWhenInventoryNotFound() {

        when(productRepository.existsById(1L)).thenReturn(true);
        when(inventoryRepository.findByProductId(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.getInventoryByProductId(1L))
                .isInstanceOf(InventoryNotFoundException.class);

        verify(productRepository).existsById(1L);
        verify(inventoryRepository).findByProductId(1L);
    }

    @Test
    void getInventoryByProductId_shouldReturnInventory() {

        Product product = new Product();
        product.setId(1L);
        product.setName("think pad t14");
        product.setSku("KDDD_256");

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProduct(product);
        inventory.setQuantityOnHand(0);
        inventory.setReorderLevel(0);

        when(productRepository.existsById(1L)).thenReturn(true);
        when(inventoryRepository.findByProductId(1L)).thenReturn(Optional.of(inventory));

        InventoryResponse response = inventoryService.getInventoryByProductId(1L);

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new InventoryResponse(
                        1L,
                        1L,
                        "think pad t14",
                        "KDDD_256",
                        0,
                        0
                ));

        verify(productRepository).existsById(1L);
        verify(inventoryRepository).findByProductId(1L);
    }

}

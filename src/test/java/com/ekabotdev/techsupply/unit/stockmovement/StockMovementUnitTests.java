package com.ekabotdev.techsupply.unit.stockmovement;


import com.ekabotdev.techsupply.inventory.entity.Inventory;
import com.ekabotdev.techsupply.inventory.exception.InventoryNotFoundException;
import com.ekabotdev.techsupply.inventory.repository.InventoryRepository;
import com.ekabotdev.techsupply.product.entity.Product;
import com.ekabotdev.techsupply.product.exception.ProductNotFoundException;
import com.ekabotdev.techsupply.product.repository.ProductRepository;
import com.ekabotdev.techsupply.stockmovement.dto.StockMovementHistory;
import com.ekabotdev.techsupply.stockmovement.dto.StockMovementRequest;
import com.ekabotdev.techsupply.stockmovement.dto.StockMovementResponse;
import com.ekabotdev.techsupply.stockmovement.entity.StockMovement;
import com.ekabotdev.techsupply.stockmovement.entity.StockMovementType;
import com.ekabotdev.techsupply.stockmovement.exception.InsufficientStockException;
import com.ekabotdev.techsupply.stockmovement.exception.MovementNotFoundException;
import com.ekabotdev.techsupply.stockmovement.repository.StockMovementRepository;
import com.ekabotdev.techsupply.stockmovement.service.StockMovementService;
import com.ekabotdev.techsupply.user.entity.User;
import com.ekabotdev.techsupply.user.service.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
public class StockMovementUnitTests {

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private StockMovementService stockMovementService;


    @Test
    void createStockMovement_shouldThrowExceptionWhenProductNotFound() {

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("employee@techsupply.com");

        StockMovementRequest request = new StockMovementRequest(
                1L,
                StockMovementType.STOCK_IN,
                10,
                "Delivered to warehouse"
        );

        when(currentUserService.getCurrentUser()).thenReturn(mockUser);
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stockMovementService.createStockMovement(request))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository).findById(1L);
        verifyNoInteractions(inventoryRepository, stockMovementRepository);
    }

    @Test
    void createStockMovement_shouldThrowExceptionWhenInventoryNotFound() {

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("employee@techsupply.com");

        Product product = new Product();
        product.setId(1L);

        StockMovementRequest request = new StockMovementRequest(
                1L,
                StockMovementType.STOCK_IN,
                10,
                "Delivered to warehouse"
        );

        when(currentUserService.getCurrentUser()).thenReturn(mockUser);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(inventoryRepository.findByProductIdForUpdate(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> stockMovementService.createStockMovement(request))
                .isInstanceOf(InventoryNotFoundException.class);

        verify(productRepository).findById(1L);
        verify(inventoryRepository).findByProductIdForUpdate(1L);
        verifyNoInteractions(stockMovementRepository);
    }

    @Test
    void createStockMovement_shouldThrowExceptionWhenInsufficientStock() {

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("employee@techsupply.com");

        Product product = new Product();
        product.setId(1L);

        StockMovementRequest request = new StockMovementRequest(
                1L,
                StockMovementType.STOCK_OUT,
                10,
                "Delivered to warehouse"
        );

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setQuantityOnHand(5);


        when(currentUserService.getCurrentUser()).thenReturn(mockUser);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(inventoryRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(inventory));

        assertThatThrownBy(() -> stockMovementService.createStockMovement(request))
                .isInstanceOf(InsufficientStockException.class);

        verify(productRepository).findById(1L);
        verify(inventoryRepository).findByProductIdForUpdate(1L);
        verify(inventoryRepository, never()).save(any(Inventory.class));
        verifyNoInteractions(stockMovementRepository);


    }

    @Test
    void createStockMovement_shouldUpdateInventorAndSaveMovementForStockOutType() {
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("employee@techsupply.com");

        Product product = new Product();
        product.setId(1L);

        StockMovementRequest request = new StockMovementRequest(
                1L,
                StockMovementType.STOCK_OUT,
                10,
                "Delivered to warehouse"
        );

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setQuantityOnHand(500);


        when(currentUserService.getCurrentUser()).thenReturn(mockUser);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(inventoryRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(inventory));

        when(stockMovementRepository.save(any(StockMovement.class))).then(
                invocation -> invocation.getArgument(0)
        );

        StockMovementResponse response = stockMovementService.createStockMovement(request);

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new StockMovementResponse(
                        null,
                        1L,
                        "STOCK_OUT",
                        10,
                        500,
                        490,
                        "Delivered to warehouse",
                        1L
                ));

        verify(productRepository).findById(1L);
        verify(inventoryRepository).findByProductIdForUpdate(1L);
        verify(stockMovementRepository).save(any(StockMovement.class));

    }

    @Test
    void createStockMovement_shouldUpdateInventorAndSaveMovementForStockInType() {
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("employee@techsupply.com");

        Product product = new Product();
        product.setId(1L);

        StockMovementRequest request = new StockMovementRequest(
                1L,
                StockMovementType.STOCK_IN,
                50,
                "Delivered to warehouse"
        );

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setQuantityOnHand(100);


        when(currentUserService.getCurrentUser()).thenReturn(mockUser);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(inventoryRepository.findByProductIdForUpdate(1L)).thenReturn(Optional.of(inventory));

        when(stockMovementRepository.save(any(StockMovement.class))).then(
                invocation -> invocation.getArgument(0)
        );

        StockMovementResponse response = stockMovementService.createStockMovement(request);

        ArgumentCaptor<StockMovement> stockMovementCaptor = ArgumentCaptor.forClass(StockMovement.class);
        verify(stockMovementRepository).save(stockMovementCaptor.capture());

        StockMovement capturedStockMovement = stockMovementCaptor.getValue();
        assertThat(capturedStockMovement.getId()).isEqualTo(null);
        assertThat(capturedStockMovement.getInventory()).isEqualTo(inventory);
        assertThat(capturedStockMovement.getMovementType()).isEqualTo(StockMovementType.STOCK_IN);
        assertThat(capturedStockMovement.getNewQuantity()).isEqualTo(150);
        assertThat(capturedStockMovement.getPerformedBy()).isEqualTo(mockUser);
        assertThat(capturedStockMovement.getReason()).isEqualTo("Delivered to warehouse");



        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new StockMovementResponse(
                        null,
                        1L,
                        "STOCK_IN",
                        50,
                        100,
                        150,
                        "Delivered to warehouse",
                        1L
                ));

        verify(productRepository).findById(1L);
        verify(inventoryRepository).findByProductIdForUpdate(1L);
    }

    @Test
    void  getAllStockMovementHistory_shouldReturnMovementHistoryPage() {

        PageRequest pageable = PageRequest.of(0, 10);

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("employee@techsupply.com");

        Product product = new Product();
        product.setId(1L);
        product.setName("Dell Latitude");
        product.setSku("1000");

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProduct(product);

        StockMovement movement = new StockMovement();
        movement.setId(1L);
        movement.setInventory(inventory);
        movement.setMovementType(StockMovementType.STOCK_IN);
        movement.setNewQuantity(100);
        movement.setPreviousQuantity(50);
        movement.setReason("Delivered by supplier");
        movement.setQuantity(50);
        movement.setPerformedBy(mockUser);

        Page<StockMovement> movements = new PageImpl<>(List.of(movement));
        when(stockMovementRepository.findAllByOrderByCreatedAtDesc(pageable)).thenReturn(movements);

        Page<StockMovementHistory> response = stockMovementService.getAllStockMovementHistory(pageable);

        assertThat(response.getContent())
                .usingRecursiveComparison()
                .isEqualTo( List.of(new StockMovementHistory(
                       1L,
                       1L,
                        1L,
                        "Dell Latitude",
                        "1000",
                        "STOCK_IN",
                        50,
                        50,
                        100,
                        "Delivered by supplier",
                        1L,
                        null

                )));

        verify(stockMovementRepository).findAllByOrderByCreatedAtDesc(pageable);
    }

    @Test
    void getStockMovementHistoryById_shouldThrowExceptionWhenMovementNotFound() {

        when(stockMovementRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> stockMovementService.getStockMovementHistoryById(1L))
                .isInstanceOf(MovementNotFoundException.class);

        verify(stockMovementRepository).findById(1L);
    }

    @Test
    void getStockMovementHistoryById_shouldReturnStockMovementHistory() {

        User mockUser = new User();
        mockUser.setId(1L);

        Product product = new Product();
        product.setId(1L);
        product.setName("Dell Latitude");
        product.setSku("1000");

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProduct(product);



        StockMovement stockMovement = new StockMovement();
        stockMovement.setId(1L);
        stockMovement.setMovementType(StockMovementType.STOCK_IN);
        stockMovement.setNewQuantity(100);
        stockMovement.setPreviousQuantity(50);
        stockMovement.setReason("Delivered by supplier");
        stockMovement.setQuantity(50);
        stockMovement.setPerformedBy(mockUser);
        stockMovement.setInventory(inventory);

        when(stockMovementRepository.findById(1L)).thenReturn(Optional.of(stockMovement));

        StockMovementHistory response = stockMovementService.getStockMovementHistoryById(1L);

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new StockMovementHistory(
                        1L,
                        1L,
                        1L,
                        "Dell Latitude",
                        "1000",
                        "STOCK_IN",
                        50,
                        50,
                        100,
                        "Delivered by supplier",
                        1L,
                        null

                ));

        verify(stockMovementRepository).findById(1L);
    }

    @Test
    void getAllMovementsByProductId_shouldThrowExceptionWhenProductNotFound() {

        PageRequest pageable = PageRequest.of(0, 10);

        when(productRepository.existsById(1L)).thenReturn(false);
        assertThatThrownBy(() -> stockMovementService.getAllMovementsByProductId(pageable,1L))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository).existsById(1L);
        verifyNoInteractions(stockMovementRepository);
    }

    @Test
    void getAllMovementsByProductId_shouldReturnAllMovementHistoryByProductId() {

        PageRequest pageable = PageRequest.of(0, 10);

        User mockUser = new User();
        mockUser.setId(1L);

        Product product = new Product();
        product.setId(1L);
        product.setName("Dell Latitude");
        product.setSku("1000");

        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProduct(product);



        StockMovement stockMovement = new StockMovement();
        stockMovement.setId(1L);
        stockMovement.setMovementType(StockMovementType.STOCK_IN);
        stockMovement.setNewQuantity(100);
        stockMovement.setPreviousQuantity(50);
        stockMovement.setReason("Delivered by supplier");
        stockMovement.setQuantity(50);
        stockMovement.setPerformedBy(mockUser);
        stockMovement.setInventory(inventory);

        when(productRepository.existsById(1L)).thenReturn(true);

        Page<StockMovement> movements = new PageImpl<>(List.of(stockMovement));

        when(stockMovementRepository.findAllByInventory_Product_IdOrderByCreatedAtDesc(1L,pageable)).thenReturn(movements);
        Page<StockMovementHistory> response = stockMovementService.getAllMovementsByProductId(pageable,1L);


        assertThat(response.getContent())
                .usingRecursiveComparison()
                .isEqualTo( List.of(new StockMovementHistory(
                                        1L,
                                        1L,
                                        1L,
                                        "Dell Latitude",
                                        "1000",
                                        "STOCK_IN",
                                        50,
                                        50,
                                        100,
                                        "Delivered by supplier",
                                        1L,
                                        null
                                )));
                        verify(productRepository).existsById(1L);
                        verify(stockMovementRepository).findAllByInventory_Product_IdOrderByCreatedAtDesc(1L,pageable);
    }
}

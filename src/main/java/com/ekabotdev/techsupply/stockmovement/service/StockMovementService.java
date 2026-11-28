package com.ekabotdev.techsupply.stockmovement.service;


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
import com.ekabotdev.techsupply.stockmovement.exception.InsufficientStockException;
import com.ekabotdev.techsupply.stockmovement.exception.MovementNotFoundException;
import com.ekabotdev.techsupply.stockmovement.exception.StockQuantityOverFlowException;
import com.ekabotdev.techsupply.stockmovement.exception.UnsupportedMovementTypeException;
import com.ekabotdev.techsupply.stockmovement.repository.StockMovementRepository;
import com.ekabotdev.techsupply.user.entity.User;
import com.ekabotdev.techsupply.user.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.ekabotdev.techsupply.stockmovement.entity.StockMovementType.STOCK_IN;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;

    private final ProductRepository productRepository;

    private final InventoryRepository inventoryRepository;

    private final CurrentUserService currentUserService;

    @Transactional
    public StockMovementResponse createStockMovement(StockMovementRequest request) {

        User currentUser =  currentUserService.getCurrentUser();


        Product product = productRepository.findById(request.productId()).orElseThrow(()
                -> new ProductNotFoundException("Product with id " + request.productId() + " not found"));

        Inventory inventory  = inventoryRepository.findByProductIdForUpdate(product.getId()).orElseThrow(()
                ->  new InventoryNotFoundException("Inventory for product id " + request.productId() + " not found"));

        int previousQuantity = inventory.getQuantityOnHand();
        int newQuantity;

        switch (request.movementType()) {

                case STOCK_IN ->
                        {
                            try{
                            newQuantity = Math.addExact(previousQuantity, request.quantity());
                        }
            catch (ArithmeticException e){
                throw new StockQuantityOverFlowException(
                        "Stock quantity overflow: resulting quantity " +
                                "exceeds maximum allowed limit (" + Integer.MAX_VALUE
                );
               }
            }
            case STOCK_OUT -> {
                if(request.quantity() > previousQuantity) {
                    throw new InsufficientStockException(
                            "Insufficient Stock. Available: " + previousQuantity
                    );
                }
                newQuantity = previousQuantity - request.quantity();
            }

            default -> throw new UnsupportedMovementTypeException("Unsupported movement type: " + request.movementType());

        }

        inventory.setQuantityOnHand(newQuantity);


        StockMovement stockMovement = new StockMovement();
        stockMovement.setInventory(inventory);
        stockMovement.setMovementType(request.movementType());
        stockMovement.setQuantity(request.quantity());
        stockMovement.setPreviousQuantity(previousQuantity);
        stockMovement.setReason(request.reason());
        stockMovement.setPerformedBy(currentUser);
        stockMovement.setNewQuantity(newQuantity);

        StockMovement savedStockMovement = stockMovementRepository.save(stockMovement);

        return toStockMovementResponse(savedStockMovement);

    }


    private StockMovementResponse toStockMovementResponse (StockMovement stockMovement) {
        return  new StockMovementResponse(
                stockMovement.getId(),
                stockMovement.getInventory().getId(),
                stockMovement.getMovementType().name(),
                stockMovement.getQuantity(),
                stockMovement.getPreviousQuantity(),
                stockMovement.getNewQuantity(),
                stockMovement.getReason(),
                stockMovement.getPerformedBy().getId()
        );
    }

    @Transactional(readOnly = true)
    public Page<StockMovementHistory> getAllStockMovementHistory(Pageable pageable){

        return stockMovementRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toStockMovementHistory);
    }


    private StockMovementHistory toStockMovementHistory (StockMovement stockMovement) {
        return  new StockMovementHistory(
                stockMovement.getId(),
                stockMovement.getInventory().getId(),
                stockMovement.getInventory().getProduct().getId(),
                stockMovement.getInventory().getProduct().getName(),
                stockMovement.getInventory().getProduct().getSku(),
                stockMovement.getMovementType().name(),
                stockMovement.getQuantity(),
                stockMovement.getPreviousQuantity(),
                stockMovement.getNewQuantity(),
                stockMovement.getReason(),
                stockMovement.getPerformedBy().getId(),
                stockMovement.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public StockMovementHistory getStockMovementHistoryById(Long movementId){

        StockMovement movement = stockMovementRepository.findById(movementId).orElseThrow(()
                -> new MovementNotFoundException("Movement with id " + movementId + " not found"));

        return toStockMovementHistory(movement);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementHistory> getAllMovementsByProductId(Pageable pageable, Long productId){

       if (!productRepository.existsById(productId)) {
           throw new ProductNotFoundException("Product with id " + productId + " not found");
       }
         return stockMovementRepository.findAllByInventory_Product_IdOrderByCreatedAtDesc(productId,pageable)
                 .map(this::toStockMovementHistory);
    }
}

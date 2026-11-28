package com.ekabotdev.techsupply.productprice.service;

import com.ekabotdev.techsupply.product.entity.Product;
import com.ekabotdev.techsupply.product.exception.ProductNotFoundException;
import com.ekabotdev.techsupply.product.repository.ProductRepository;
import com.ekabotdev.techsupply.productprice.dto.CreateProductPriceRequest;
import com.ekabotdev.techsupply.productprice.dto.ProductPriceResponse;
import com.ekabotdev.techsupply.productprice.entity.ProductPrice;
import com.ekabotdev.techsupply.productprice.exception.InvalidProductPriceException;
import com.ekabotdev.techsupply.productprice.exception.PriceHasNotBeenSetException;
import com.ekabotdev.techsupply.productprice.repository.ProductPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductPriceService {

    private final ProductPriceRepository productPriceRepository;
    private final ProductRepository productRepository;

    @Transactional
    public ProductPriceResponse createProductPrice(CreateProductPriceRequest request) {

        Product product = productRepository.findById(request.productId()).orElseThrow(()
                -> new ProductNotFoundException("Product with id " + request.productId() + " not found"));

        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductPriceException("Invalid amount: amount must be greater than zero");
        }

        if (request.amount().stripTrailingZeros().scale() > 2) {
            throw new InvalidProductPriceException("Invalid amount: amount must have no more than two decimal places");
        }

        ProductPrice productPrice = new ProductPrice();
        productPrice.setProduct(product);
        productPrice.setAmount(request.amount());

        ProductPrice savedProductPrice = productPriceRepository.save(productPrice);

        return toProductPriceResponse(savedProductPrice);
    }

    private ProductPriceResponse toProductPriceResponse(ProductPrice productPrice) {
        return new ProductPriceResponse(
                productPrice.getId(),
                productPrice.getProduct().getId(),
                productPrice.getAmount()
        );
    }

    @Transactional(readOnly = true)
    public ProductPriceResponse getCurrentPrice(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product with id " + productId + " not found");
        }

        ProductPrice price = productPriceRepository.findFirstByProductIdOrderByCreatedAtDescIdDesc(productId)
                .orElseThrow(()
                -> new PriceHasNotBeenSetException("Price not set"));

        return toProductPriceResponse(price);
    }

    @Transactional(readOnly = true)
    public List<ProductPriceResponse> getPriceHistory(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product with id " + productId + " not found");
        }

        return productPriceRepository.findByProductIdOrderByCreatedAtDescIdDesc(productId)
                .stream()
                .map(this::toProductPriceResponse)
                .toList();

    }
}

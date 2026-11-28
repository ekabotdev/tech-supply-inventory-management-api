package com.ekabotdev.techsupply.product.service;

import com.ekabotdev.techsupply.category.entity.Category;
import com.ekabotdev.techsupply.category.entity.CategoryStatus;
import com.ekabotdev.techsupply.category.exception.CategoryIsNotActiveException;
import com.ekabotdev.techsupply.category.exception.CategoryNotFoundException;
import com.ekabotdev.techsupply.category.repository.CategoryRepository;
import com.ekabotdev.techsupply.inventory.entity.Inventory;
import com.ekabotdev.techsupply.inventory.repository.InventoryRepository;
import com.ekabotdev.techsupply.product.dto.CreateProductRequest;
import com.ekabotdev.techsupply.product.dto.ProductResponse;
import com.ekabotdev.techsupply.product.dto.UpdateProductRequest;
import com.ekabotdev.techsupply.product.entity.Product;
import com.ekabotdev.techsupply.product.entity.ProductStatus;
import com.ekabotdev.techsupply.product.exception.ProductNotFoundException;
import com.ekabotdev.techsupply.product.exception.SkuAlreadyExistsException;
import com.ekabotdev.techsupply.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {

        if(productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new SkuAlreadyExistsException("Product with sku" + request.sku() + " already exists");
        }

        Category category = categoryRepository.findById(request.categoryId()).orElseThrow(()
                -> new CategoryNotFoundException("Category with id " + request.categoryId() + " not found"));

        if (!category.getCategoryStatus().equals(CategoryStatus.ACTIVE)) {
            throw new CategoryIsNotActiveException("Category is not active");
        }

        Product product = new Product();
        product.setName(request.name());
        product.setSku(request.sku());
        product.setDescription(request.description());
        product.setCategory(category);
        product.setStatus(ProductStatus.ACTIVE);

        Product savedProduct = productRepository.save(product);

        Inventory inventory = new  Inventory();
        inventory.setProduct(savedProduct);
        inventory.setQuantityOnHand(0);
        inventory.setReorderLevel(0);

        inventoryRepository.save(inventory);

        return toProductResponse(savedProduct);

    }


    private ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getCategory().getId(),
                product.getStatus(),
                product.getCategory().getName()
        );
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {

       return productRepository.findAll(pageable)
                .map(this::toProductResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id).orElseThrow(()
                -> new ProductNotFoundException("Product with id " + id + " not found"));

        return toProductResponse(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {

        Product product = productRepository.findById(id).orElseThrow(()
                -> new ProductNotFoundException("Product with id " + id + " not found"));

        Category category = categoryRepository.findById(request.categoryId()).orElseThrow(()
                -> new CategoryNotFoundException("Category with id " + request.categoryId() + " not found"));

        if (!category.getCategoryStatus().equals(CategoryStatus.ACTIVE)) {
            throw new CategoryIsNotActiveException("Category is not active");
        }

        product.setName(request.name());
        product.setDescription(request.description());
        product.setCategory(category);

        Product updatedProduct = productRepository.save(product);

        return toProductResponse(updatedProduct);
    }

    public ProductResponse updateProductStatus(Long id) {

        Product product = productRepository.findById(id).orElseThrow(()
                -> new ProductNotFoundException("Product with id " + id + " not found"));

        product.setStatus(ProductStatus.INACTIVE);

        Product updatedProduct = productRepository.save(product);
        return toProductResponse(updatedProduct);
    }
}

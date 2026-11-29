package com.ekabotdev.techsupply.unit.product;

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
import com.ekabotdev.techsupply.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductUnitTests {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct_shouldThrowExceptionWhenSkuAlreadyExists() {
        CreateProductRequest request = new CreateProductRequest(
                "ThinkPad",
                "EOEI5505043",
                "",
                1L
        );

        when(productRepository.existsBySkuIgnoreCase("EOEI5505043")).thenReturn(true);

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(SkuAlreadyExistsException.class);

        verify(productRepository).existsBySkuIgnoreCase("EOEI5505043");
        verify(productRepository, never()).save(any(Product.class));

    }

    @Test
    void createCategory_shouldThrowExceptionWhenCategoryNotFound() {
        CreateProductRequest request = new CreateProductRequest(
                "ThinkPad",
                "EOEI5505043",
                "",
                1L
        );

        when(productRepository.existsBySkuIgnoreCase("EOEI5505043")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(CategoryNotFoundException.class);

        verify(productRepository).existsBySkuIgnoreCase("EOEI5505043");
        verify(categoryRepository).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void createProduct_shouldThrowExceptionWhenCategoryNotActive() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");
        category.setDescription("Best sellers");
        category.setCategoryStatus(CategoryStatus.INACTIVE);

        CreateProductRequest request = new CreateProductRequest(
                "ThinkPad",
                "EOEI5505043",
                "",
                1L
        );

        when(productRepository.existsBySkuIgnoreCase("EOEI5505043")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(CategoryIsNotActiveException.class);

        verify(productRepository).existsBySkuIgnoreCase("EOEI5505043");
        verify(categoryRepository).findById(1L);
        verify(productRepository, never()).save(any(Product.class));

    }

    @Test
    void createProduct_shouldSaveAndReturnProductResponse() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");
        category.setDescription("Best sellers");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        CreateProductRequest request = new CreateProductRequest(
                "ThinkPad",
                "EOEI5505043",
                "",
                1L
        );

        when(productRepository.existsBySkuIgnoreCase("EOEI5505043")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class))). then(
                invocation -> invocation.getArgument(0));

        when(inventoryRepository.save(any(Inventory.class))).then(
                invocation -> invocation.getArgument(0)
        );


        ProductResponse response = productService.createProduct(request);

        ArgumentCaptor<Inventory> inventoryCaptor = ArgumentCaptor.forClass(Inventory.class);
        verify(inventoryRepository).save(inventoryCaptor.capture());

        Inventory capturedInventory = inventoryCaptor.getValue();

        assertThat(capturedInventory.getId()).isNull();
        assertThat(capturedInventory.getProduct()).isNotNull();
        assertThat(capturedInventory.getQuantityOnHand()).isZero();
        assertThat(capturedInventory.getReorderLevel()).isZero();

        ArgumentCaptor<Product> productCaptor =
                ArgumentCaptor.forClass(Product.class);

        verify(productRepository).save(productCaptor.capture());

        Product savedProduct = productCaptor.getValue();

        assertThat(capturedInventory.getProduct())
                .isSameAs(savedProduct);

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new ProductResponse(
                        null,
                        "ThinkPad",
                        "EOEI5505043",
                        "",
                        1L,
                        ProductStatus.ACTIVE,
                        "Monitor"
                ));

        verify(productRepository).existsBySkuIgnoreCase("EOEI5505043");
        verify(categoryRepository).findById(1L);
    }

    @Test
    void getAllProducts_shouldReturnAllProducts() {
        PageRequest pageable = PageRequest.of(0, 10);

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");

        Product product = new Product();
        product.setId(1L);
        product.setName("ThinkPad");
        product.setDescription("Best sellers");
        product.setSku("FLKFFO3030");
        product.setStatus(ProductStatus.ACTIVE);
        product.setCategory(category);

        Page<Product> products = new PageImpl<>(List.of(product));
        when(productRepository.findAll(pageable)).thenReturn(products);

        Page<ProductResponse> response = productService.getAllProducts(pageable);

        assertThat(response.getContent())
                .usingRecursiveComparison()
                .isEqualTo(List.of(new ProductResponse(
                        1L,
                        "ThinkPad",
                        "FLKFFO3030",
                        "Best sellers",
                        1L,
                        ProductStatus.ACTIVE,
                        "Monitor"

                )));

        verify(productRepository).findAll(pageable);
    }

    @Test
    void getProductById_shouldThrowExceptionWhenProductNotFound() {

        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(1L))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getProductById_shouldReturnProductResponse() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");

        Product product = new Product();
        product.setId(1L);
        product.setName("ThinkPad");
        product.setDescription("Best sellers");
        product.setSku("FLKFFO3030");
        product.setCategory(category);
        product.setStatus(ProductStatus.ACTIVE);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.getProductById(1L);
        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new ProductResponse(
                        1L,
                        "ThinkPad",
                        "FLKFFO3030",
                        "Best sellers",
                        1L,
                        ProductStatus.ACTIVE,
                        "Monitor"
                ));

        verify(productRepository).findById(1L);
    }

    @Test
    void updateProduct_shouldThrowExceptionWhenProductNotFound() {

       UpdateProductRequest request = new UpdateProductRequest(
             "ThinkPad",
               "Best sellers",
               1L
       );

        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(1L,request))
                .isInstanceOf(ProductNotFoundException.class);

        verify(productRepository).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProduct_shouldThrowExceptionWhenCategoryNotFound() {

        Product product = new Product();
        product.setId(1L);

        UpdateProductRequest request = new UpdateProductRequest(
                "ThinkPad",
                "Best sellers",
                1L
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(1L,request))
                .isInstanceOf(CategoryNotFoundException.class);

        verify(productRepository).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProduct_shouldThrowExceptionWhenCategoryNotActive() {

        UpdateProductRequest request = new UpdateProductRequest(
                "ThinkPad",
                "Best sellers",
                1L
        );

        Product product = new Product();
        product.setId(1L);

        Category category = new Category();
        category.setId(1L);
        category.setCategoryStatus(CategoryStatus.INACTIVE);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThatThrownBy(() -> productService.updateProduct(1L,request))
                .isInstanceOf(CategoryIsNotActiveException.class);

        verify(productRepository).findById(1L);
        verify(categoryRepository).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProduct_shouldSaveAndReturnProductResponse() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");
        category.setCategoryStatus(CategoryStatus.ACTIVE);


        UpdateProductRequest request = new UpdateProductRequest(
                "Dell Yoga",
                "Best sellers",
                1L
        );

        Product product = new Product();
        product.setId(1L);
        product.setName("ThinkPad");
        product.setCategory(category);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class))).thenAnswer(
                invocation -> invocation.getArgument(0));

        ProductResponse response = productService.updateProduct(1L,request);
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Dell Yoga");

        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));

    }

    @Test
    void createProduct_whenInventoryInitializationFails_shouldFailProductCreation() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");
        category.setDescription("Best sellers");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        CreateProductRequest request = new CreateProductRequest(
                "ThinkPad",
                "EOEI5505043",
                "",
                1L
        );

        when(productRepository.existsBySkuIgnoreCase("EOEI5505043")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class))).thenAnswer(
                invocation -> invocation.getArgument(0));

        when(inventoryRepository.save(any(Inventory.class))).thenThrow(
                new RuntimeException("Database error while initializing inventory"));

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error while initializing inventory");

        verify(productRepository).existsBySkuIgnoreCase("EOEI5505043");
        verify(productRepository).save(any(Product.class));
        verify(inventoryRepository).save(any(Inventory.class));

    }
}

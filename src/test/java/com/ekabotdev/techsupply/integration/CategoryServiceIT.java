package com.ekabotdev.techsupply.integration;

import com.ekabotdev.techsupply.category.dto.CategoryResponse;
import com.ekabotdev.techsupply.category.dto.CreateCategoryRequest;
import com.ekabotdev.techsupply.category.dto.UpdateCategoryRequest;
import com.ekabotdev.techsupply.category.entity.Category;
import com.ekabotdev.techsupply.category.entity.CategoryStatus;
import com.ekabotdev.techsupply.category.exception.CategoryAlreadyExistsException;
import com.ekabotdev.techsupply.category.exception.CategoryNotFoundException;
import com.ekabotdev.techsupply.category.repository.CategoryRepository;
import com.ekabotdev.techsupply.category.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class CategoryServiceIT {

    @Container
    @ServiceConnection
    static final MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.4");

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldCreateCategoryAndPersistIt() {

        CreateCategoryRequest request = new CreateCategoryRequest(
                "Laptops" + UUID.randomUUID(),
                "Best sellers"
        );

        CategoryResponse response = categoryService.createCategory(request);

        Category savedCategory = categoryRepository.findById(response.id()).orElseThrow();

        assertThat(savedCategory.getId()).isNotNull();
        assertThat(savedCategory.getName()).isEqualTo(request.name());
        assertThat(savedCategory.getDescription()).isEqualTo(request.description());
        assertThat(response.id()).isNotNull();
        assertThat(response.name()).isEqualTo(request.name());
        assertThat(response.description()).isEqualTo(request.description());
        assertThat(response.status()).isEqualTo(CategoryStatus.ACTIVE);
    }

    @Test
    void shouldRejectDuplicateCategoryNameIgnoringCase() {
        String uniqueName = "Laptops-" + UUID.randomUUID();

        Category existingCategory = new Category();
        existingCategory.setName(uniqueName);
        existingCategory.setDescription("Existing category");
        existingCategory.setCategoryStatus(CategoryStatus.ACTIVE);

        categoryRepository.saveAndFlush(existingCategory);

        CreateCategoryRequest duplicateRequest = new CreateCategoryRequest(
                uniqueName.toUpperCase(Locale.ROOT),
                "Duplicate category"
        );

        assertThatThrownBy(() -> categoryService.createCategory(duplicateRequest))
                .isInstanceOf(CategoryAlreadyExistsException.class);

        assertThat(categoryRepository.existsByNameIgnoreCase(uniqueName))
                .isTrue();
    }

    @Test
    void shouldUpdateCategoryAndPersistChanges() {

        Category category = new Category();
        category.setName("Laptops" + UUID.randomUUID());
        category.setDescription("Category updated");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        UpdateCategoryRequest request = new UpdateCategoryRequest(
                "Monitors" + UUID.randomUUID(),
                "Best sellers"
        );

        Category savedCategory = categoryRepository.saveAndFlush(category);

        CategoryResponse response = categoryService.updateCategory(savedCategory.getId(), request);

        assertThat(response.id()).isEqualTo(savedCategory.getId());
        assertThat(response.name()).isEqualTo(request.name());
        assertThat(response.description()).isEqualTo(request.description());
        assertThat(response.status()).isEqualTo(CategoryStatus.ACTIVE);

        Category updatedCategory = categoryRepository.findById(response.id()).orElseThrow();

        assertThat(updatedCategory.getId()).isEqualTo(savedCategory.getId());
        assertThat(updatedCategory.getName()).isEqualTo(request.name());
        assertThat(updatedCategory.getDescription()).isEqualTo(request.description());
        assertThat(updatedCategory.getCategoryStatus()).isEqualTo(CategoryStatus.ACTIVE);
    }

    @Test
    void shouldThrowCategoryNotFoundExceptionWhenUpdatingNonExistingCategory() {
        UpdateCategoryRequest request = new UpdateCategoryRequest(
                "Monitors" + UUID.randomUUID(),
                "Best sellers"
        );

        assertThatThrownBy(() -> categoryService.updateCategory(99999L, request))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void shouldDeactivateCategoryAndPersistItStatus() {
        Category category = new Category();
        category.setName("Laptops" + UUID.randomUUID());
        category.setDescription("Category deactivated");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        Category savedCategory = categoryRepository.saveAndFlush(category);

        assertThat(savedCategory.getCategoryStatus())
                .isEqualTo(CategoryStatus.ACTIVE);

        CategoryResponse response = categoryService.updateCategoryStatus(savedCategory.getId());

        Category updatedCategory = categoryRepository.findById(response.id()).orElseThrow();

        assertThat(response.id()).isEqualTo(savedCategory.getId());
        assertThat(response.name()).isEqualTo(savedCategory.getName());
        assertThat(response.description()).isEqualTo(savedCategory.getDescription());
        assertThat(response.status()).isEqualTo(CategoryStatus.INACTIVE);

        assertThat(updatedCategory.getId()).isEqualTo(savedCategory.getId());
        assertThat(updatedCategory.getCategoryStatus()).isEqualTo(CategoryStatus.INACTIVE);
        assertThat(updatedCategory.getName()).isEqualTo(savedCategory.getName());
        assertThat(updatedCategory.getDescription()).isEqualTo(savedCategory.getDescription());
    }

    @Test
    void shouldThrowCategoryNotFoundExceptionWhenDeactivatingNonExistingCategory() {

        assertThatThrownBy(() -> categoryService.updateCategoryStatus(99999L))
                .isInstanceOf(CategoryNotFoundException.class);
    }


}

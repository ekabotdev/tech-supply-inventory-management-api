
package com.ekabotdev.techsupply.integration;

import com.ekabotdev.techsupply.category.entity.Category;
import com.ekabotdev.techsupply.category.entity.CategoryStatus;
import com.ekabotdev.techsupply.category.repository.CategoryRepository;
import com.ekabotdev.techsupply.category.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class CategoryRepositoryIT {

    @Container
    @ServiceConnection
    static final MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.4");

    @Test
    void shouldStartApplicationContextWithRealDatabase() {
        assertThat(mysql.isRunning()).isTrue();
    }

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CategoryService categoryService;

    @Test
    void shouldSaveAndRetrieveCategory() {

        Category category = new Category();
        category.setName("Integration test" + UUID.randomUUID());
        category.setDescription("Category created by an integration test");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        Category savedCategory = categoryRepository.saveAndFlush(category);

        Category retrievedCategory = categoryRepository.findById(savedCategory.getId()).orElseThrow();

        assertThat(retrievedCategory.getId()).isNotNull();
        assertThat(retrievedCategory.getName()).isEqualTo(category.getName());
        assertThat(retrievedCategory.getDescription()).isEqualTo(category.getDescription());
        assertThat(retrievedCategory.getCategoryStatus()).isEqualTo(CategoryStatus.ACTIVE);
    }

    @Test
    void shouldFindCategoryByNameIgnoreCase() {
        Category category = new Category();
        category.setName("Network Equipment" + UUID.randomUUID());
        category.setDescription("Category created by an integration test");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        Category savedCategory = categoryRepository.saveAndFlush(category);


        assertThat(categoryRepository.existsByNameIgnoreCase
                (savedCategory.getName())).isTrue();
       assertThat(categoryRepository.existsByNameIgnoreCase(savedCategory.getName()
               .toUpperCase(Locale.ROOT))).isTrue();
        assertThat(categoryRepository.existsByNameIgnoreCase("Laptops")).isFalse();

        assertThat(categoryRepository.existsByNameIgnoreCase("Missing category")).isFalse();
    }

    @Test
    void shouldCheckCategoryNameExistsExcludingCurrentCategory() {
        Category categoryA = new Category();
        categoryA.setName("Laptops" + UUID.randomUUID());
        categoryA.setDescription("CategoryA created by an integration test");
        categoryA.setCategoryStatus(CategoryStatus.ACTIVE);

        Category categoryB = new Category();
        categoryB.setName("Networking" + UUID.randomUUID());
        categoryB.setDescription("CategoryB created by an integration test");
        categoryB.setCategoryStatus(CategoryStatus.ACTIVE);

        Category savedCategoryA = categoryRepository.saveAndFlush(categoryA);
        Category savedCategoryB = categoryRepository.saveAndFlush(categoryB);

        assertThat(categoryRepository.existsByNameIgnoreCaseAndIdNot
                (savedCategoryA.getName(), savedCategoryA.getId())).isFalse();

        assertThat(categoryRepository.existsByNameIgnoreCaseAndIdNot
                (savedCategoryA.getName(),savedCategoryB.getId())).isTrue();

        assertThat(categoryRepository.existsByNameIgnoreCaseAndIdNot
                ("Printers", savedCategoryA.getId())).isFalse();
    }

    @Test
    void shouldReturnCategoriesWithPaginationAndSorting() {
        Category categoryA = new Category();
        categoryA.setName("Laptops" + UUID.randomUUID());
        categoryA.setDescription("CategoryA created by an integration test");
        categoryA.setCategoryStatus(CategoryStatus.ACTIVE);

        Category categoryB = new Category();
        categoryB.setName("Networking" + UUID.randomUUID());
        categoryB.setDescription("CategoryB created by an integration test");
        categoryB.setCategoryStatus(CategoryStatus.ACTIVE);

        Category categoryC = new Category();
        categoryC.setName("Monitors" + UUID.randomUUID());
        categoryC.setDescription("CategoryC created by an integration test");
        categoryC.setCategoryStatus(CategoryStatus.ACTIVE);

         categoryRepository.saveAndFlush(categoryA);
         categoryRepository.saveAndFlush(categoryB);
         categoryRepository.saveAndFlush(categoryC);

        PageRequest pageable = PageRequest.of(0, 2,
                Sort.by("name").ascending());

        Page<Category> categoryPage1 = categoryRepository.findAll(pageable);

        assertThat(categoryPage1.getTotalElements()).isGreaterThanOrEqualTo(3);
        assertThat(categoryPage1.getNumberOfElements()).isEqualTo(2);
        assertThat(categoryPage1.getNumber()).isZero();
        assertThat(categoryPage1.getSize()).isEqualTo(2);
        assertThat(categoryPage1.getContent())
                .extracting(Category::getName)
                .isSorted();


        PageRequest pageable2 = PageRequest.of(1, 2,
                Sort.by("name").ascending());
        Page<Category> categoryPage2 = categoryRepository.findAll(pageable2);

        assertThat(categoryPage2.getNumberOfElements()).isEqualTo(1);
        assertThat(categoryPage2.getTotalElements()).isGreaterThanOrEqualTo(3);
        assertThat(categoryPage2.getNumber()).isEqualTo(1);
        assertThat(categoryPage2.getSize()).isEqualTo(2);

        assertThat(categoryPage2.getContent())
                .extracting(Category::getName)
                .isSorted();

    }
}


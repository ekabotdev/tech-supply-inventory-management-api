package com.ekabotdev.techsupply.unit.category;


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
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryUnitTests {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;


    @Test
    void  createCategory_shouldThrowExceptionWhenCategoryAlreadyExistsByName () {
        CreateCategoryRequest request = new CreateCategoryRequest(
                "Monitor",
                "Best sellers"
        );

        when(categoryRepository.existsByNameIgnoreCase("Monitor")).thenReturn(true);

        assertThatThrownBy(()->categoryService.createCategory(request))
                .isInstanceOf(CategoryAlreadyExistsException.class);

        verify(categoryRepository).existsByNameIgnoreCase("Monitor");
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void  createCategory_shouldSaveAndReturnCategoryResponse() {
        CreateCategoryRequest request = new CreateCategoryRequest(
                "Monitor",
                "Best sellers"
        );

        when(categoryRepository.existsByNameIgnoreCase("Monitor")).thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .then(invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.createCategory(request);

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new CategoryResponse(
                        null,
                        "Monitor",
                        "Best sellers",
                        CategoryStatus.ACTIVE
                ));

        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createCategory_shouldRejectCategoryNameRegardlessOfCase () {

        CreateCategoryRequest request = new CreateCategoryRequest(
                "MONITOR",
                "Best sellers"
        );

        when(categoryRepository.existsByNameIgnoreCase("MONITOR")).thenReturn(true);
        assertThatThrownBy(()->categoryService.createCategory(request))
                .isInstanceOf(CategoryAlreadyExistsException.class);

        verify(categoryRepository).existsByNameIgnoreCase("MONITOR");
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void getAllCategories_shouldReturnAllCategories() {

        PageRequest pageable = PageRequest.of(0, 10);

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");
        category.setDescription("Best sellers");
        category.setCategoryStatus(CategoryStatus.ACTIVE);


        Page<Category> categories = new PageImpl<>(List.of(category));

        when(categoryRepository.findAll(pageable)).thenReturn(categories);

        Page<CategoryResponse> response = categoryService.getAllCategories(pageable);

        assertThat(response.getContent())
        .usingRecursiveComparison()
                .isEqualTo(List.of(new CategoryResponse(
                        1L,
                        "Monitor",
                        "Best sellers",
                        CategoryStatus.ACTIVE
                )));

        verify(categoryRepository).findAll(pageable);
    }

    @Test
    void getCategoryById_shouldThrowExceptionWhenCategoryNotFound() {

        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(()->categoryService.getCategoryById(1L))
                .isInstanceOf(CategoryNotFoundException.class);

        verify(categoryRepository).findById(1L);
    }

    @Test
    void getCategoryById_shouldReturnCategory() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");
        category.setDescription("Best sellers");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        CategoryResponse response = categoryService.getCategoryById(1L);

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new CategoryResponse(
                        1L,
                        "Monitor",
                        "Best sellers",
                        CategoryStatus.ACTIVE
                ));
    }

    @Test
    void updateCategory_shouldThrowExceptionWhenCategoryNotFound() {

        UpdateCategoryRequest request = new UpdateCategoryRequest(
                "Laptops",
                "Best sellers"
        );

        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(()->categoryService.updateCategory(1L, request))
                .isInstanceOf(CategoryNotFoundException.class);

        verify(categoryRepository).findById(1L);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateCategory_shouldSaveAndReturnCategoryResponse() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");
        category.setDescription("Best sellers");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        UpdateCategoryRequest request = new UpdateCategoryRequest(
                "Laptops",
                "Best sellers"
        );

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Laptops", 1L)).thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .then(invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.updateCategory(1L, request);

        assertThat(response)
                .usingRecursiveComparison()
                        .isEqualTo(new CategoryResponse(
                                1L,
                                "Laptops",
                                "Best sellers",
                                CategoryStatus.ACTIVE
                        ));
        verify(categoryRepository).findById(1L);
        verify(categoryRepository).existsByNameIgnoreCaseAndIdNot("Laptops", 1L);
        verify(categoryRepository).save(any(Category.class));

    }

    @Test
    void updateCategory_shouldThrowExceptionWhenCategoryAlreadyExists() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Monitor");
        category.setDescription("Best sellers");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        UpdateCategoryRequest request = new UpdateCategoryRequest(
                "Laptops",
                "Best sellers"
        );

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Laptops", 1L)).thenReturn(true);

        assertThatThrownBy(() -> categoryService.updateCategory(1L, request))
                .isInstanceOf(CategoryAlreadyExistsException.class);

        verify(categoryRepository).findById(1L);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateCategory_shouldAllowKeepingTheSameName() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Laptops");
        category.setDescription("Best sellers");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        UpdateCategoryRequest request = new UpdateCategoryRequest(
                "Laptops",
                "Black November"
        );

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Laptops", 1L)).thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .then(invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.updateCategory(1L, request);
        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new CategoryResponse(
                        1L,
                        "Laptops",
                        "Black November",
                        CategoryStatus.ACTIVE
                ));

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).existsByNameIgnoreCaseAndIdNot("Laptops", 1L);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void updateCategoryStatus_shouldThrowExceptionWhenCategoryNotFound() {

        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy( () -> categoryService.updateCategoryStatus(1L))
                .isInstanceOf(CategoryNotFoundException.class);

        verify(categoryRepository).findById(1L);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateCategoryStatus_shouldSaveAndReturnCategoryResponse() {

        Category category = new Category();
        category.setId(1L);
        category.setName("Laptops");
        category.setDescription("Best sellers");
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        when(categoryRepository.save(any(Category.class))).then
                (invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.updateCategoryStatus(1L);

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(any(Category.class));


        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(new CategoryResponse(
                        1L,
                        "Laptops",
                        "Best sellers",
                        CategoryStatus.INACTIVE
                ));
        verify(categoryRepository, never()).deleteById(anyLong());
    }
}

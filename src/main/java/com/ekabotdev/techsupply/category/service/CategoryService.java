package com.ekabotdev.techsupply.category.service;

import com.ekabotdev.techsupply.category.dto.CategoryResponse;
import com.ekabotdev.techsupply.category.dto.CreateCategoryRequest;
import com.ekabotdev.techsupply.category.dto.UpdateCategoryRequest;
import com.ekabotdev.techsupply.category.entity.Category;
import com.ekabotdev.techsupply.category.entity.CategoryStatus;
import com.ekabotdev.techsupply.category.exception.CategoryAlreadyExistsException;
import com.ekabotdev.techsupply.category.exception.CategoryNotFoundException;
import com.ekabotdev.techsupply.category.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {

        if (categoryRepository.existsByNameIgnoreCase(request.name())) {

            throw new CategoryAlreadyExistsException
                    ("Category with name  "  + request.name() + " already exists");
        }

        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());
        category.setCategoryStatus(CategoryStatus.ACTIVE);

        Category savedCategory = categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getCategoryStatus());
    }

    public Page<CategoryResponse> getAllCategories(Pageable pageable) {
         return categoryRepository.findAll(pageable)
                .map(this::toResponse);
    }

    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(()
                -> new CategoryNotFoundException("Category with id " + id + " not found"));

        return toResponse(category);
    }

    public CategoryResponse updateCategory(Long id ,UpdateCategoryRequest request) {

        Category category = categoryRepository.findById(id).orElseThrow(()
                -> new CategoryNotFoundException("Category with id " + id + " not found"));

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {

            throw new CategoryAlreadyExistsException("Category with name " + request.name() + " already exists");
        }

        category.setName(request.name());
        category.setDescription(request.description());

        Category savedCategory = categoryRepository.save(category);
        return toResponse(savedCategory);
    }

    public CategoryResponse updateCategoryStatus(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(()
                -> new CategoryNotFoundException("Category with id " + id + " not found"));

        category.setCategoryStatus(CategoryStatus.INACTIVE);

        Category savedCategory = categoryRepository.save(category);
        return toResponse(savedCategory);
    }
}

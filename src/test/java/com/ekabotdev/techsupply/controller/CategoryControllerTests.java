package com.ekabotdev.techsupply.controller;


import com.ekabotdev.techsupply.category.controller.CategoryController;
import com.ekabotdev.techsupply.category.dto.CategoryResponse;
import com.ekabotdev.techsupply.category.dto.CreateCategoryRequest;
import com.ekabotdev.techsupply.category.dto.UpdateCategoryRequest;
import com.ekabotdev.techsupply.category.entity.CategoryStatus;
import com.ekabotdev.techsupply.category.exception.CategoryNotFoundException;
import com.ekabotdev.techsupply.category.service.CategoryService;
import com.ekabotdev.techsupply.user.auth.JwtAuthenticationFilter;
import com.ekabotdev.techsupply.user.config.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(CategoryController.class)
@Import(SecurityConfig.class)
public class CategoryControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CategoryService categoryService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(inv -> {
            ServletRequest req = inv.getArgument(0);
            ServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldCreateCategorySuccessfully() throws Exception {
        CreateCategoryRequest request = new CreateCategoryRequest(
                "Laptops",
                "Best sellers"
        );
        CategoryResponse response = new CategoryResponse(
                1L,
                "Laptops",
                "Best sellers",
                CategoryStatus.ACTIVE
        );

        String requestBody = objectMapper.writeValueAsString(request);

        when(categoryService.createCategory(any(CreateCategoryRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value("Best sellers"))
                .andExpect(jsonPath("$.name").value("Laptops"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.id").value(1L));


        ArgumentCaptor<CreateCategoryRequest> captor = ArgumentCaptor.forClass(CreateCategoryRequest.class);
        verify(categoryService, times(1)).createCategory(captor.capture());

        CreateCategoryRequest capturedRequest = captor.getValue();
        assertThat(capturedRequest.name()).isEqualTo("Laptops");
        assertThat(capturedRequest.description()).isEqualTo("Best sellers");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectCategoryCreationWithBlankName() throws Exception {

        CreateCategoryRequest request = new CreateCategoryRequest(
                "",
                "Best sellers"
        );

        CategoryResponse response = new CategoryResponse(
                1L,
                "",
                "Best sellers",
                CategoryStatus.ACTIVE
        );

        String requestBody = objectMapper.writeValueAsString(request);

        when(categoryService.createCategory(any(CreateCategoryRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).createCategory(any(CreateCategoryRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnAllCategoriesSuccessfully() throws Exception {

        CategoryResponse firstCategory = new CategoryResponse(
                1L,
                "Laptops",
                "Best sellers",
                CategoryStatus.ACTIVE
        );

        CategoryResponse secondCategory = new CategoryResponse(
                2L,
                "Networking",
                "Networking equipment",
                CategoryStatus.ACTIVE
        );

        Page<CategoryResponse> categoryPage = new PageImpl<>(List.of(firstCategory, secondCategory),
                PageRequest.of(0, 10), 2);

        when(categoryService.getAllCategories(any(Pageable.class))).thenReturn(categoryPage);

        mockMvc.perform(get("/api/v1/categories")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].name").value("Laptops"))
                .andExpect(jsonPath("$.content[1].id").value(2L))
                .andExpect(jsonPath("$.content[1].name").value("Networking"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);

        verify(categoryService).getAllCategories(captor.capture());

        Pageable capturedPageable = captor.getValue();
        assertThat(capturedPageable.getPageNumber()).isEqualTo(0);
        assertThat(capturedPageable.getPageSize()).isEqualTo(10);

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnCategoryById() throws Exception {

        CategoryResponse categoryResponse = new CategoryResponse(
                1L,
                "Laptops",
                "Best sellers",
                CategoryStatus.ACTIVE
        );

        when(categoryService.getCategoryById(1L)).thenReturn(categoryResponse);
        mockMvc.perform(get("/api/v1/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Laptops"))
                .andExpect(jsonPath("$.description").value("Best sellers"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(categoryService).getCategoryById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldThrowCategoryNotFoundException() throws Exception {

        when(categoryService.getCategoryById(999L)).thenThrow(new CategoryNotFoundException("Category not found"));

        mockMvc.perform(get("/api/v1/categories/999"))
                .andExpect(status().isNotFound());

        verify(categoryService).getCategoryById(999L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateCategorySuccessfully() throws Exception {
        CategoryResponse categoryResponse = new CategoryResponse(
                1L,
                "Monitor",
                "Best sellers",
                CategoryStatus.ACTIVE
        );

        UpdateCategoryRequest request = new UpdateCategoryRequest(
                "Monitor",
                "Best sellers"
        );
        String requestBody = objectMapper.writeValueAsString(request);

        when(categoryService.updateCategory(eq(1L), any(UpdateCategoryRequest.class)))
                .thenReturn(categoryResponse);

        mockMvc.perform(put("/api/v1/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Monitor"))
                .andExpect(jsonPath("$.description").value("Best sellers"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        ArgumentCaptor<UpdateCategoryRequest> captor = ArgumentCaptor.forClass(UpdateCategoryRequest.class);
        verify(categoryService, times(1)).updateCategory(eq(1L), captor.capture());

        UpdateCategoryRequest capturedRequest = captor.getValue();
        assertThat(capturedRequest.name()).isEqualTo("Monitor");
        assertThat(capturedRequest.description()).isEqualTo("Best sellers");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldThrowCategoryNotFoundExceptionWhenUpdateCategoryFails() throws Exception {

        CategoryResponse categoryResponse = new CategoryResponse(
                1L,
                "Laptops",
                "Best sellers",
                CategoryStatus.ACTIVE
        );

        String requestBody = objectMapper.writeValueAsString(categoryResponse);

        when(categoryService.updateCategory(eq(999L), any(UpdateCategoryRequest.class)))
                .thenThrow(new CategoryNotFoundException("Category not found"));

        mockMvc.perform(put("/api/v1/categories/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound());

        verify(categoryService).updateCategory(eq(999L), any(UpdateCategoryRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeactivateCategorySuccessfully() throws Exception {

        CategoryResponse categoryResponse = new CategoryResponse(
                1L,
                "Laptops",
                "Best sellers",
                CategoryStatus.INACTIVE
        );

        when(categoryService.updateCategoryStatus(eq(1L))).thenReturn(categoryResponse);
        mockMvc.perform(patch("/api/v1/categories/1/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Laptops"))
                .andExpect(jsonPath("$.description").value("Best sellers"))
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        verify(categoryService).updateCategoryStatus(1L);

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deactivateCategory_shouldReturnNotFoundWhenCategoryDoesNotExist() throws Exception {

        when(categoryService.updateCategoryStatus(eq(999L))).thenThrow(new CategoryNotFoundException("Category not found"));
        mockMvc.perform(patch("/api/v1/categories/999/deactivate"))
                .andExpect(status().isNotFound());

        verify(categoryService).updateCategoryStatus(999L);
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void shouldRejectCategoryCreationWithCustomerRole() throws Exception {

        CreateCategoryRequest request = new CreateCategoryRequest(
                "Laptops",
                "Best sellers"
        );

        CategoryResponse response = new CategoryResponse(
                1L,
                "Laptops",
                "Best sellers",
                CategoryStatus.ACTIVE
        );

        String requestBody = objectMapper.writeValueAsString(request);
        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isForbidden());

        verify(categoryService,never()).createCategory(any(CreateCategoryRequest.class));
    }
}

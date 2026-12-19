
package com.ekabotdev.techsupply.ai.service;

import com.ekabotdev.techsupply.ai.dto.ProductSuggestionRequest;
import com.ekabotdev.techsupply.ai.dto.ProductSuggestionResponse;
import com.ekabotdev.techsupply.ai.exception.AiServiceException;
import com.ekabotdev.techsupply.category.entity.Category;
import com.ekabotdev.techsupply.category.entity.CategoryStatus;
import com.ekabotdev.techsupply.category.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductSuggestionServiceTest {

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @Mock
    private CategoryRepository categoryRepository;

    private ProductSuggestionService productSuggestionService;

    @BeforeEach
    void setUp() {
        when(chatClientBuilder.build()).thenReturn(chatClient);

        productSuggestionService = new ProductSuggestionService(
                chatClientBuilder,
                categoryRepository
        );
    }

    private void mockChatClientResponse(ProductSuggestionResponse response) {

        when(chatClient.prompt()).thenReturn(requestSpec);

        when(requestSpec.system(anyString())).thenReturn(requestSpec);

        when(requestSpec.user(anyString())).thenReturn(requestSpec);

        when(requestSpec.call()).thenReturn(callResponseSpec);

        when(callResponseSpec.entity(ProductSuggestionResponse.class))
                .thenReturn(response);
    }

    private void mockActiveCategory(String categoryName) {

        Category category = mock(Category.class);

        when(category.getName()).thenReturn(categoryName);

        when(categoryRepository.findAllByCategoryStatus(CategoryStatus.ACTIVE))
                .thenReturn(List.of(category));
    }

    @Test
    void shouldGenerateProductSuggestionSuccessfully() {

        mockActiveCategory("Electronics");

        ProductSuggestionResponse aiResponse =
                new ProductSuggestionResponse(
                        "Wireless Keyboard",
                        "A rechargeable wireless keyboard.",
                        "Electronics"
                );

        mockChatClientResponse(aiResponse);

        ProductSuggestionRequest request =
                new ProductSuggestionRequest("Wireless rechargeable keyboard");

        ProductSuggestionResponse result =
                productSuggestionService.suggestProduct(request);

        assertNotNull(result);

        assertEquals("Wireless Keyboard", result.suggestedName());

        assertEquals(
                "A rechargeable wireless keyboard.",
                result.suggestedDescription()
        );

        assertEquals("Electronics", result.suggestedCategoryName());

        verify(categoryRepository)
                .findAllByCategoryStatus(CategoryStatus.ACTIVE);

        verify(callResponseSpec)
                .entity(ProductSuggestionResponse.class);
    }

    @Test
    void shouldThrowExceptionWhenNoActiveCategoriesExist() {

        when(categoryRepository.findAllByCategoryStatus(CategoryStatus.ACTIVE))
                .thenReturn(List.of());

        ProductSuggestionRequest request =
                new ProductSuggestionRequest("Wireless keyboard");

        assertThrows(
                AiServiceException.class,
                () -> productSuggestionService.suggestProduct(request)
        );

        verifyNoInteractions(chatClient);
    }

    @Test
    void shouldRejectUnknownCategory() {

        mockActiveCategory("Electronics");

        mockChatClientResponse(
                new ProductSuggestionResponse(
                        "Wireless Keyboard",
                        "A wireless keyboard.",
                        "Furniture"
                )
        );

        ProductSuggestionRequest request =
                new ProductSuggestionRequest("Wireless keyboard");

        assertThrows(
                AiServiceException.class,
                () -> productSuggestionService.suggestProduct(request)
        );
    }

    @Test
    void shouldRejectIncompleteAiResponse() {

        mockActiveCategory("Electronics");

        mockChatClientResponse(
                new ProductSuggestionResponse(
                        "",
                        "A wireless keyboard.",
                        "Electronics"
                )
        );

        ProductSuggestionRequest request =
                new ProductSuggestionRequest("Wireless keyboard");

        assertThrows(
                AiServiceException.class,
                () -> productSuggestionService.suggestProduct(request)
        );
    }

    @Test
    void shouldRejectNullAiResponse() {

        mockActiveCategory("Electronics");

        mockChatClientResponse(null);

        ProductSuggestionRequest request =
                new ProductSuggestionRequest("Wireless keyboard");

        assertThrows(
                AiServiceException.class,
                () -> productSuggestionService.suggestProduct(request)
        );
    }

    @Test
    void shouldWrapGeminiFailure() {

        mockActiveCategory("Electronics");

        when(chatClient.prompt()).thenReturn(requestSpec);

        when(requestSpec.system(anyString())).thenReturn(requestSpec);

        when(requestSpec.user(anyString())).thenReturn(requestSpec);

        when(requestSpec.call()).thenReturn(callResponseSpec);

        when(callResponseSpec.entity(ProductSuggestionResponse.class))
                .thenThrow(new RuntimeException("Gemini API unavailable"));

        ProductSuggestionRequest request =
                new ProductSuggestionRequest("Wireless keyboard");

        AiServiceException exception = assertThrows(
                AiServiceException.class,
                () -> productSuggestionService.suggestProduct(request)
        );

        assertEquals(
                "Unable to generate product suggestions at this time.",
                exception.getMessage()
        );

        assertNotNull(exception.getCause());
    }

    @Test
    void shouldTrimSuggestedValues() {

        mockActiveCategory("Electronics");

        mockChatClientResponse(
                new ProductSuggestionResponse(
                        "  Wireless Keyboard  ",
                        "  A rechargeable wireless keyboard.  ",
                        "  Electronics  "
                )
        );

        ProductSuggestionResponse result =
                productSuggestionService.suggestProduct(
                        new ProductSuggestionRequest("Wireless keyboard")
                );

        assertEquals("Wireless Keyboard", result.suggestedName());

        assertEquals(
                "A rechargeable wireless keyboard.",
                result.suggestedDescription()
        );

        assertEquals("Electronics", result.suggestedCategoryName());
    }

    @Test
    void shouldAcceptCategorySuggestionIgnoringCase() {

        mockActiveCategory("Electronics");

        mockChatClientResponse(
                new ProductSuggestionResponse(
                        "Wireless Keyboard",
                        "A rechargeable keyboard.",
                        "electronics"
                )
        );

        ProductSuggestionResponse result =
                productSuggestionService.suggestProduct(
                        new ProductSuggestionRequest("Wireless keyboard")
                );

        assertEquals("Electronics", result.suggestedCategoryName());
    }
}

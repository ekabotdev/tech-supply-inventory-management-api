package com.ekabotdev.techsupply.ai.dto;

public record ProductSuggestionResponse(
        String suggestedName,
        String suggestedDescription,
        String suggestedCategoryName
) {
}

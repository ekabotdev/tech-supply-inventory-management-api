
package com.ekabotdev.techsupply.ai.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductSuggestionRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void shouldAcceptValidDescription() {
        var request = new ProductSuggestionRequest(
                "Wireless keyboard with Bluetooth connectivity"
        );

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectBlankDescription() {
        var request = new ProductSuggestionRequest(" ");

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldRejectDescriptionExceeding1000Characters() {
        var request = new ProductSuggestionRequest("a".repeat(1001));

        var violations = validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldAcceptDescriptionOfExactly1000Characters() {
        var request = new ProductSuggestionRequest("a".repeat(1000));

        var violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }
}

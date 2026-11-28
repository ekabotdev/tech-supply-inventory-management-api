package com.ekabotdev.techsupply.category.exception;

public class CategoryIsNotActiveException extends RuntimeException {
    public CategoryIsNotActiveException(String message) {
        super(message);
    }
}

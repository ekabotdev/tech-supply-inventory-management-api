package com.ekabotdev.techsupply.product.exception;

public class SkuAlreadyExistsException extends RuntimeException{
    public SkuAlreadyExistsException(String message) {
        super(message);
    }
}

package com.ekabotdev.techsupply.inventory.exception;

public class InventoryNotFoundException extends RuntimeException {
    public InventoryNotFoundException (String message) {
        super(message);
    }
}

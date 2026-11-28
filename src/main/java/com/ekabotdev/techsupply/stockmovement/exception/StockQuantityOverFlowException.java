package com.ekabotdev.techsupply.stockmovement.exception;

public class StockQuantityOverFlowException extends RuntimeException {
    public StockQuantityOverFlowException (String message) {
        super(message);
    }
}

package com.ekabotdev.techsupply.stockmovement.exception;

public class MovementNotFoundException extends RuntimeException{
    public MovementNotFoundException(String message){
        super(message);
    }
}

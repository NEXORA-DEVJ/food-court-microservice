package com.pragma.foodcourt.domain.exception;

public class DishNotFoundException extends ResourceNotFoundException {

    public DishNotFoundException(String message) {
        super(message);
    }
}
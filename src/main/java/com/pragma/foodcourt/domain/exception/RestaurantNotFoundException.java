package com.pragma.foodcourt.domain.exception;

public class RestaurantNotFoundException extends ResourceNotFoundException {

    public RestaurantNotFoundException(String message) {
        super(message);
    }
}
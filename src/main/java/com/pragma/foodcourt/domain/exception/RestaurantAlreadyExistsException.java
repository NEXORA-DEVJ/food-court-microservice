package com.pragma.foodcourt.domain.exception;

public class RestaurantAlreadyExistsException extends ResourceAlreadyExistsException {

    public RestaurantAlreadyExistsException(String message) {
        super(message);
    }
}
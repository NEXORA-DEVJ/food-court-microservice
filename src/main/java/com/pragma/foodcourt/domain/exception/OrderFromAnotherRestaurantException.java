package com.pragma.foodcourt.domain.exception;

public class OrderFromAnotherRestaurantException extends ForbiddenOperationException {

    public OrderFromAnotherRestaurantException(String message) {
        super(message);
    }
}
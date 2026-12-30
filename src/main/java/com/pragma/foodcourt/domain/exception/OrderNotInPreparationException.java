package com.pragma.foodcourt.domain.exception;

public class OrderNotInPreparationException extends ResourceAlreadyExistsException {

    public OrderNotInPreparationException(String message) {
        super(message);
    }
}
package com.pragma.foodcourt.domain.exception;

public class OrderNotCancellableException extends ResourceAlreadyExistsException {

    public OrderNotCancellableException(String message) {
        super(message);
    }
}
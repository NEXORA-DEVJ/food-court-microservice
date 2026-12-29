package com.pragma.foodcourt.domain.exception;

public class OrderNotPendingException extends ResourceAlreadyExistsException {

    public OrderNotPendingException(String message) {
        super(message);
    }
}
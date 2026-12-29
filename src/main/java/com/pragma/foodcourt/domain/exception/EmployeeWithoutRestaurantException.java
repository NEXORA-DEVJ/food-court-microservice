package com.pragma.foodcourt.domain.exception;

public class EmployeeWithoutRestaurantException extends ForbiddenOperationException {

    public EmployeeWithoutRestaurantException(String message) {
        super(message);
    }
}
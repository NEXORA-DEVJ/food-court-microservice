package com.pragma.foodcourt.domain.util;

import com.pragma.foodcourt.domain.exception.InvalidPaginationException;

public final class PaginationValidator {

    private PaginationValidator() {
        throw new IllegalStateException("Utility class");
    }

    public static void validate(Integer pageNumber, Integer pageSize) {

        validateMinimum(pageNumber, DomainConstants.MIN_PAGE_NUMBER, FieldName.PAGE_NUMBER);
        validateMinimum(pageSize, DomainConstants.MIN_PAGE_SIZE, FieldName.PAGE_SIZE);
    }

    private static void validateMinimum(Integer value, int minimum, FieldName field) {

        if (value == null) {

            throw new InvalidPaginationException(DomainMessages.requiredField(field));
        }

        if (value < minimum) {

            throw new InvalidPaginationException(DomainMessages.minimumValue(field, minimum));
        }
    }
}
package com.pragma.foodcourt.domain.util;

import com.pragma.foodcourt.domain.exception.InvalidPaginationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaginationValidatorTest {

    @ParameterizedTest
    @CsvSource({"0, 1", "0, 10", "5, 50"})
    void shouldAcceptValidPagination(int pageNumber, int pageSize) {

        assertDoesNotThrow(() -> PaginationValidator.validate(pageNumber, pageSize));
    }

    @Test
    void shouldRejectMissingPageNumber() {

        InvalidPaginationException exception = assertThrows(InvalidPaginationException.class,
                () -> PaginationValidator.validate(null, 10));

        assertEquals("Page number is required", exception.getMessage());
    }

    @Test
    void shouldRejectMissingPageSize() {

        InvalidPaginationException exception = assertThrows(InvalidPaginationException.class,
                () -> PaginationValidator.validate(0, null));

        assertEquals("Page size is required", exception.getMessage());
    }

    @Test
    void shouldRejectNegativePageNumber() {

        InvalidPaginationException exception = assertThrows(InvalidPaginationException.class,
                () -> PaginationValidator.validate(-1, 10));

        assertEquals("Page number must be greater than or equal to 0", exception.getMessage());
    }

    @Test
    void shouldRejectPageSizeLowerThanOne() {

        InvalidPaginationException exception = assertThrows(InvalidPaginationException.class,
                () -> PaginationValidator.validate(0, 0));

        assertEquals("Page size must be greater than or equal to 1", exception.getMessage());
    }
}
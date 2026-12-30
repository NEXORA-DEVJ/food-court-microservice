package com.pragma.foodcourt.infrastructure.output.pin.adapter;

import org.junit.jupiter.api.RepeatedTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SecureRandomPinAdapterTest {

    private static final String SIX_DIGITS_REGEX = "^[0-9]{6}$";

    private final SecureRandomPinAdapter secureRandomPinAdapter = new SecureRandomPinAdapter();

    @RepeatedTest(20)
    void shouldAlwaysGenerateSixDigits() {

        assertTrue(secureRandomPinAdapter.generatePin().matches(SIX_DIGITS_REGEX));
    }
}
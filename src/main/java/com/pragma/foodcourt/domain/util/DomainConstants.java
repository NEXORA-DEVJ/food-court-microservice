package com.pragma.foodcourt.domain.util;

public final class DomainConstants {

    public static final String OWNER_ROLE_NAME = "OWNER";
    public static final int MAX_PHONE_LENGTH = 13;
    public static final String NUMERIC_REGEX = "^[0-9]+$";
    public static final String PHONE_REGEX = "^\\+?[0-9]+$";
    public static final String TIME_ZONE_ID = "America/Bogota";
    public static final int MIN_DISH_PRICE = 1;

    private DomainConstants() {
        throw new IllegalStateException("Utility class");
    }
}
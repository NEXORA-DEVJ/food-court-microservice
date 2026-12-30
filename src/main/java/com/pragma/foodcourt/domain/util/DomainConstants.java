package com.pragma.foodcourt.domain.util;

public final class DomainConstants {

    public static final int MAX_PHONE_LENGTH = 13;
    public static final String NUMERIC_REGEX = "^[0-9]+$";
    public static final String PHONE_REGEX = "^\\+?[0-9]+$";
    public static final String TIME_ZONE_ID = "America/Bogota";
    public static final int MIN_DISH_PRICE = 1;
    public static final int MAX_DISH_NAME_LENGTH = 100;
    public static final int MAX_DISH_DESCRIPTION_LENGTH = 500;
    public static final int MAX_URL_LENGTH = 500;
    public static final int MAX_RESTAURANT_NAME_LENGTH = 100;
    public static final int MAX_NIT_LENGTH = 30;
    public static final int MAX_ADDRESS_LENGTH = 150;
    public static final int MIN_PAGE_NUMBER = 0;
    public static final int MIN_PAGE_SIZE = 1;
    public static final int MIN_DISH_QUANTITY = 1;
    public static final int ORDER_PIN_LENGTH = 6;

    private DomainConstants() {
        throw new IllegalStateException("Utility class");
    }
}
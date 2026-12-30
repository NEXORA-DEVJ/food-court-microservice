package com.pragma.foodcourt.domain.util;

public enum FieldName {

    DISH_NAME("Dish name"),
    DESCRIPTION("Description"),
    IMAGE_URL("Image URL"),
    RESTAURANT_NAME("Restaurant name"),
    NIT("NIT"),
    ADDRESS("Address"),
    PHONE("Phone"),
    LOGO_URL("Logo URL"),
    ACTIVE_STATUS("Active status"),
    PAGE_NUMBER("Page number"),
    PAGE_SIZE("Page size"),
    QUANTITY("Quantity"),
    ORDER_STATUS("Order status"),
    ORDER_PIN("PIN");

    private final String label;

    FieldName(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
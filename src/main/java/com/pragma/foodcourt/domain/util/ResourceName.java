package com.pragma.foodcourt.domain.util;

public enum ResourceName {

    DISH("Dish"),
    RESTAURANT("Restaurant"),
    CATEGORY("Category"),
    OWNER("Owner"),
    EMPLOYEE("Employee"),
    ORDER("Order");

    private final String label;

    ResourceName(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
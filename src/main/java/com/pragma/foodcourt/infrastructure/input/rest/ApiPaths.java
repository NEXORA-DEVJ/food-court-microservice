package com.pragma.foodcourt.infrastructure.input.rest;

public final class ApiPaths {

    public static final String RESTAURANTS = "/api/v1/restaurants";
    public static final String DISHES = "/api/v1/dishes";
    public static final String ANY_DISH = DISHES + "/*";
    public static final String ID_SEGMENT = "/{id}";
    public static final String STATUS_SEGMENT = ID_SEGMENT + "/status";
    public static final String DISH_STATUS = DISHES + STATUS_SEGMENT;
    public static final String RESTAURANT_EMPLOYEES = RESTAURANTS + "/{restaurantId}/employees";
    public static final String RESTAURANT_DISHES = RESTAURANTS + "/{restaurantId}/dishes";
    public static final String ORDERS = "/api/v1/orders";

    private ApiPaths() {
        throw new IllegalStateException("Utility class");
    }
}
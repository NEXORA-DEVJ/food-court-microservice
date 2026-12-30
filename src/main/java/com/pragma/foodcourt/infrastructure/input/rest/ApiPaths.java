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
    public static final String ASSIGN_SEGMENT = ID_SEGMENT + "/assign";
    public static final String ORDER_ASSIGNMENT = ORDERS + ASSIGN_SEGMENT;
    public static final String READY_SEGMENT = ID_SEGMENT + "/ready";
    public static final String ORDER_READY = ORDERS + READY_SEGMENT;
    public static final String DELIVER_SEGMENT = ID_SEGMENT + "/deliver";
    public static final String ORDER_DELIVERY = ORDERS + DELIVER_SEGMENT;
    public static final String CANCEL_SEGMENT = ID_SEGMENT + "/cancel";
    public static final String ORDER_CANCELLATION = ORDERS + CANCEL_SEGMENT;

    private ApiPaths() {
        throw new IllegalStateException("Utility class");
    }
}
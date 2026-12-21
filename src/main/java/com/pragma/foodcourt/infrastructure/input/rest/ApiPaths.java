package com.pragma.foodcourt.infrastructure.input.rest;

public final class ApiPaths {

    public static final String RESTAURANTS = "/api/v1/restaurants";
    public static final String DISHES = "/api/v1/dishes";
    public static final String ANY_DISH = DISHES + "/*";
    public static final String ID_SEGMENT = "/{id}";

    private ApiPaths() {
        throw new IllegalStateException("Utility class");
    }
}
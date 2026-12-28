package com.pragma.foodcourt.infrastructure.input.rest;

public final class PaginationParams {

    public static final String PAGE = "page";
    public static final String SIZE = "size";
    public static final String DEFAULT_PAGE = "0";
    public static final String DEFAULT_SIZE = "10";

    private PaginationParams() {
        throw new IllegalStateException("Utility class");
    }
}
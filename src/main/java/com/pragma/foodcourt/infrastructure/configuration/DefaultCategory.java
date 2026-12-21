package com.pragma.foodcourt.infrastructure.configuration;

public enum DefaultCategory {

    STARTER("Appetizers and starter dishes"),
    MAIN_COURSE("Main dishes and principal meals"),
    DESSERT("Sweet treats and desserts"),
    BEVERAGE("Cold and hot drinks");

    private final String description;

    DefaultCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
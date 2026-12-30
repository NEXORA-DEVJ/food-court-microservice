package com.pragma.foodcourt.application.util;

public final class RequestValidationMessages {

    private static final String REQUIRED_SUFFIX = " is required";

    public static final String DISH_NAME_REQUIRED = "Dish name" + REQUIRED_SUFFIX;
    public static final String DISH_PRICE_REQUIRED = "Dish price" + REQUIRED_SUFFIX;
    public static final String DESCRIPTION_REQUIRED = "Description" + REQUIRED_SUFFIX;
    public static final String IMAGE_URL_REQUIRED = "Image URL" + REQUIRED_SUFFIX;
    public static final String CATEGORY_ID_REQUIRED = "Category id" + REQUIRED_SUFFIX;
    public static final String RESTAURANT_ID_REQUIRED = "Restaurant id" + REQUIRED_SUFFIX;
    public static final String RESTAURANT_NAME_REQUIRED = "Restaurant name" + REQUIRED_SUFFIX;
    public static final String NIT_REQUIRED = "NIT" + REQUIRED_SUFFIX;
    public static final String ADDRESS_REQUIRED = "Address" + REQUIRED_SUFFIX;
    public static final String PHONE_REQUIRED = "Phone" + REQUIRED_SUFFIX;
    public static final String LOGO_URL_REQUIRED = "Logo URL" + REQUIRED_SUFFIX;
    public static final String OWNER_ID_REQUIRED = "Owner id" + REQUIRED_SUFFIX;
    public static final String EMPLOYEE_ID_REQUIRED = "Employee id" + REQUIRED_SUFFIX;
    public static final String ACTIVE_STATUS_REQUIRED = "Active status" + REQUIRED_SUFFIX;
    public static final String DISHES_REQUIRED = "At least one dish" + REQUIRED_SUFFIX;
    public static final String DISH_ID_REQUIRED = "Dish id" + REQUIRED_SUFFIX;
    public static final String QUANTITY_REQUIRED = "Quantity" + REQUIRED_SUFFIX;
    public static final String PIN_REQUIRED = "PIN" + REQUIRED_SUFFIX;

    private RequestValidationMessages() {
        throw new IllegalStateException("Utility class");
    }
}
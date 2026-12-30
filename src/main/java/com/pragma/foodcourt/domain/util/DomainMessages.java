package com.pragma.foodcourt.domain.util;

public final class DomainMessages {

    public static final String INVALID_DISH_PRICE = "Dish price must be an integer greater than 0";
    public static final String DISH_UPDATE_FIELDS_REQUIRED = "At least price or description must be provided";
    public static final String DESCRIPTION_BLANK = "Description cannot be blank";
    public static final String RESTAURANT_NAME_ONLY_DIGITS = "Restaurant name cannot contain only digits";
    public static final String NIT_ALREADY_EXISTS = "A restaurant with this NIT already exists";
    public static final String NOT_RESTAURANT_OWNER = "Only the owner of the restaurant can manage its dishes";
    public static final String NOT_RESTAURANT_OWNER_FOR_EMPLOYEES = "Only the owner of the restaurant can assign its employees";
    public static final String EMPLOYEE_ALREADY_ASSIGNED = "Employee is already assigned to a restaurant";
    public static final String ORDER_DISHES_REQUIRED = "Order must contain at least one dish";
    public static final String DUPLICATED_ORDER_DISH = "Each dish can appear only once in the order";
    public static final String DISH_FROM_ANOTHER_RESTAURANT = "All dishes must belong to the selected restaurant";
    public static final String ORDER_IN_PROCESS = "Client already has an order in process";
    public static final String EMPLOYEE_WITHOUT_RESTAURANT = "Employee is not assigned to any restaurant";
    public static final String ORDER_FROM_ANOTHER_RESTAURANT = "Order belongs to another restaurant";
    public static final String ORDER_NOT_PENDING = "Only pending orders can be assigned";
    public static final String NOT_ASSIGNED_EMPLOYEE = "Only the employee assigned to the order can mark it as ready";
    public static final String ORDER_NOT_IN_PREPARATION = "Only orders in preparation can be marked as ready";
    public static final String NOT_ORDER_CLIENT = "Only the client who placed the order can cancel it";
    public static final String ORDER_NOT_CANCELLABLE = "Lo sentimos, tu pedido ya está en preparación y no puede cancelarse";
    public static final String ORDER_NOT_READY = "Only ready orders can be delivered";
    public static final String INCORRECT_ORDER_PIN = "PIN does not match the one sent to the client";

    private static final String REQUIRED_FIELD = "%s is required";
    private static final String MAX_LENGTH_EXCEEDED = "%s must have at most %d characters";
    private static final String ONLY_DIGITS = "%s must contain only digits";
    private static final String INVALID_PHONE = "%s must have at most %d characters, digits only and optional leading '+'";
    private static final String NULL_DATA = "%s data must not be null";
    private static final String INVALID_ID = "%s id must be a positive number";
    private static final String NOT_FOUND_BY_ID = "%s with id %d was not found";
    private static final String USER_WITHOUT_ROLE = "User with id %d does not have %s role";
    private static final String MINIMUM_VALUE = "%s must be greater than or equal to %d";
    private static final String DISH_NOT_AVAILABLE = "Dish with id %d is not available";
    private static final String ORDER_READY_SMS = "Your order %d is ready. Claim it with PIN %s";

    private DomainMessages() {
        throw new IllegalStateException("Utility class");
    }

    public static String requiredField(FieldName field) {
        return String.format(REQUIRED_FIELD, field.getLabel());
    }

    public static String maxLengthExceeded(FieldName field, int maxLength) {
        return String.format(MAX_LENGTH_EXCEEDED, field.getLabel(), maxLength);
    }

    public static String onlyDigits(FieldName field) {
        return String.format(ONLY_DIGITS, field.getLabel());
    }

    public static String invalidPhone(int maxLength) {
        return String.format(INVALID_PHONE, FieldName.PHONE.getLabel(), maxLength);
    }

    public static String nullData(ResourceName resource) {
        return String.format(NULL_DATA, resource.getLabel());
    }

    public static String invalidId(ResourceName resource) {
        return String.format(INVALID_ID, resource.getLabel());
    }

    public static String notFoundById(ResourceName resource, Long id) {
        return String.format(NOT_FOUND_BY_ID, resource.getLabel(), id);
    }

    public static String userWithoutRole(Long userId, String roleName) {
        return String.format(USER_WITHOUT_ROLE, userId, roleName);
    }

    public static String minimumValue(FieldName field, int minimum) {
        return String.format(MINIMUM_VALUE, field.getLabel(), minimum);
    }

    public static String dishNotAvailable(Long dishId) {
        return String.format(DISH_NOT_AVAILABLE, dishId);
    }

    public static String orderReadySms(Long orderId, String pin) {
        return String.format(ORDER_READY_SMS, orderId, pin);
    }
}
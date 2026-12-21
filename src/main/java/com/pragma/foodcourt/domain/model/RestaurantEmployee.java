package com.pragma.foodcourt.domain.model;

public class RestaurantEmployee {

    private Long id;
    private Long restaurantId;
    private Long employeeId;

    public RestaurantEmployee() {

        // Explicit no-arg constructor required for object instantiation and mapper bindings
    }

    public RestaurantEmployee(Long restaurantId, Long employeeId) {

        this.restaurantId = restaurantId;
        this.employeeId = employeeId;
    }

    public Long getId() {

        return id;
    }

    public void setId(Long id) {

        this.id = id;
    }

    public Long getRestaurantId() {

        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {

        this.restaurantId = restaurantId;
    }

    public Long getEmployeeId() {

        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {

        this.employeeId = employeeId;
    }
}
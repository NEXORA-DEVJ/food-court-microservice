package com.pragma.foodcourt.domain.model;

import java.time.LocalDateTime;
import java.util.List;

public class Order {

    private Long id;
    private Long clientId;
    private Long restaurantId;
    private LocalDateTime date;
    private OrderStatus status;
    private Long employeeId;
    private String pin;
    private List<OrderDish> dishes;

    public Order() {

        // Explicit no-arg constructor required for object instantiation and mapper bindings
    }

    public Long getId() {

        return id;
    }

    public void setId(Long id) {

        this.id = id;
    }

    public Long getClientId() {

        return clientId;
    }

    public void setClientId(Long clientId) {

        this.clientId = clientId;
    }

    public Long getRestaurantId() {

        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {

        this.restaurantId = restaurantId;
    }

    public LocalDateTime getDate() {

        return date;
    }

    public void setDate(LocalDateTime date) {

        this.date = date;
    }

    public OrderStatus getStatus() {

        return status;
    }

    public void setStatus(OrderStatus status) {

        this.status = status;
    }

    public Long getEmployeeId() {

        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {

        this.employeeId = employeeId;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public List<OrderDish> getDishes() {

        return dishes;
    }

    public void setDishes(List<OrderDish> dishes) {

        this.dishes = dishes;
    }
}
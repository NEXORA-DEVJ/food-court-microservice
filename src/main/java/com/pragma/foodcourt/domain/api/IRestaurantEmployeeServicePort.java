package com.pragma.foodcourt.domain.api;

import com.pragma.foodcourt.domain.model.RestaurantEmployee;

public interface IRestaurantEmployeeServicePort {

    RestaurantEmployee assignEmployee(Long restaurantId, Long employeeId);
}
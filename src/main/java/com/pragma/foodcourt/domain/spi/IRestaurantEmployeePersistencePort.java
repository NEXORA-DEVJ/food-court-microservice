package com.pragma.foodcourt.domain.spi;

import com.pragma.foodcourt.domain.model.RestaurantEmployee;

public interface IRestaurantEmployeePersistencePort {

    RestaurantEmployee saveRestaurantEmployee(RestaurantEmployee restaurantEmployee);

    boolean existsByEmployeeId(Long employeeId);
}
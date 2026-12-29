package com.pragma.foodcourt.domain.spi;

import com.pragma.foodcourt.domain.model.RestaurantEmployee;

import java.util.Optional;

public interface IRestaurantEmployeePersistencePort {

    RestaurantEmployee saveRestaurantEmployee(RestaurantEmployee restaurantEmployee);

    boolean existsByEmployeeId(Long employeeId);

    Optional<RestaurantEmployee> findByEmployeeId(Long employeeId);
}
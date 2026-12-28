package com.pragma.foodcourt.domain.spi;

import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;

import java.util.Optional;

public interface IRestaurantPersistencePort {

    Restaurant saveRestaurant(Restaurant restaurant);

    boolean existsByNit(String nit);

    Optional<Restaurant> findById(Long id);

    PageResult<Restaurant> findAllOrderedByName(int pageNumber, int pageSize);
}
package com.pragma.foodcourt.domain.api;

import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;

public interface IRestaurantServicePort {

    Restaurant createRestaurant(Restaurant restaurant);

    Restaurant findRestaurantById(Long id);

    PageResult<Restaurant> findAllRestaurants(Integer pageNumber, Integer pageSize);
}
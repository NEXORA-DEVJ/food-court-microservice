package com.pragma.foodcourt.domain.spi;

import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.PageResult;

import java.util.Optional;

public interface IDishPersistencePort {

    Dish saveDish(Dish dish);

    Optional<Dish> findById(Long id);

    PageResult<Dish> findActiveByRestaurant(Long restaurantId, int pageNumber, int pageSize);

    PageResult<Dish> findActiveByRestaurantAndCategory(Long restaurantId, Long categoryId, int pageNumber, int pageSize);
}
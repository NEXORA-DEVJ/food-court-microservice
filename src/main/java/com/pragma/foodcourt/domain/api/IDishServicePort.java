package com.pragma.foodcourt.domain.api;

import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.PageResult;

public interface IDishServicePort {

    Dish createDish(Dish dish);

    Dish updateDish(Long dishId, Integer price, String description);

    Dish changeDishStatus(Long dishId, Boolean active);

    PageResult<Dish> findDishesByRestaurant(Long restaurantId, Long categoryId, Integer pageNumber, Integer pageSize);
}
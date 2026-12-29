package com.pragma.foodcourt.application.handler;

import com.pragma.foodcourt.application.dto.request.CreateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishStatusRequestDto;
import com.pragma.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;

public interface IDishHandler {

    DishResponseDto createDish(CreateDishRequestDto createDishRequestDto);

    DishResponseDto updateDish(Long dishId, UpdateDishRequestDto updateDishRequestDto);

    DishResponseDto changeDishStatus(Long dishId, UpdateDishStatusRequestDto updateDishStatusRequestDto);

    PageResponseDto<DishResponseDto> findDishesByRestaurant(
            Long restaurantId,
            Long categoryId,
            Integer pageNumber,
            Integer pageSize
    );
}
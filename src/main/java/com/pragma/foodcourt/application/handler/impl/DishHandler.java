package com.pragma.foodcourt.application.handler.impl;

import com.pragma.foodcourt.application.dto.request.CreateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishStatusRequestDto;
import com.pragma.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.handler.IDishHandler;
import com.pragma.foodcourt.application.mapper.IDishRequestMapper;
import com.pragma.foodcourt.application.mapper.IDishResponseMapper;
import com.pragma.foodcourt.domain.api.IDishServicePort;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DishHandler implements IDishHandler {

    private final IDishServicePort dishServicePort;
    private final IDishRequestMapper dishRequestMapper;
    private final IDishResponseMapper dishResponseMapper;

    @Override
    public DishResponseDto createDish(CreateDishRequestDto createDishRequestDto) {

        Dish dish = dishRequestMapper.toDish(createDishRequestDto);
        Dish createdDish = dishServicePort.createDish(dish);
        return dishResponseMapper.toResponseDto(createdDish);
    }

    @Override
    public DishResponseDto updateDish(Long dishId, UpdateDishRequestDto updateDishRequestDto) {

        Dish updatedDish = dishServicePort.updateDish(
                dishId,
                updateDishRequestDto.getPrice(),
                updateDishRequestDto.getDescription()
        );

        return dishResponseMapper.toResponseDto(updatedDish);
    }

    @Override
    public DishResponseDto changeDishStatus(Long dishId, UpdateDishStatusRequestDto updateDishStatusRequestDto) {

        Dish updatedDish = dishServicePort.changeDishStatus(dishId, updateDishStatusRequestDto.getActive());

        return dishResponseMapper.toResponseDto(updatedDish);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<DishResponseDto> findDishesByRestaurant(
            Long restaurantId,
            Long categoryId,
            Integer pageNumber,
            Integer pageSize
    ) {
        PageResult<Dish> dishPage = dishServicePort.findDishesByRestaurant(restaurantId, categoryId, pageNumber, pageSize);

        return dishResponseMapper.toPageResponseDto(dishPage);
    }
}
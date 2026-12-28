package com.pragma.foodcourt.application.handler.impl;

import com.pragma.foodcourt.application.dto.request.CreateRestaurantRequestDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.foodcourt.application.handler.IRestaurantHandler;
import com.pragma.foodcourt.application.mapper.IRestaurantRequestMapper;
import com.pragma.foodcourt.application.mapper.IRestaurantResponseMapper;
import com.pragma.foodcourt.domain.api.IRestaurantServicePort;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RestaurantHandler implements IRestaurantHandler {

    private final IRestaurantServicePort restaurantServicePort;
    private final IRestaurantRequestMapper restaurantRequestMapper;
    private final IRestaurantResponseMapper restaurantResponseMapper;

    @Override
    public RestaurantResponseDto createRestaurant(CreateRestaurantRequestDto createRestaurantRequestDto) {

        Restaurant restaurant = restaurantRequestMapper.toRestaurant(createRestaurantRequestDto);
        Restaurant createdRestaurant = restaurantServicePort.createRestaurant(restaurant);

        return restaurantResponseMapper.toResponseDto(createdRestaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantResponseDto findRestaurantById(Long id) {

        Restaurant foundRestaurant = restaurantServicePort.findRestaurantById(id);

        return restaurantResponseMapper.toResponseDto(foundRestaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<RestaurantSummaryResponseDto> findAllRestaurants(Integer pageNumber, Integer pageSize) {

        PageResult<Restaurant> restaurantPage = restaurantServicePort.findAllRestaurants(pageNumber, pageSize);

        return restaurantResponseMapper.toSummaryPageResponseDto(restaurantPage);
    }
}
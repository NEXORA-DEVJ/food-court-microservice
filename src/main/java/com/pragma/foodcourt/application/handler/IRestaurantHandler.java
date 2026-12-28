package com.pragma.foodcourt.application.handler;

import com.pragma.foodcourt.application.dto.request.CreateRestaurantRequestDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantSummaryResponseDto;

public interface IRestaurantHandler {

    RestaurantResponseDto createRestaurant(CreateRestaurantRequestDto createRestaurantRequestDto);

    RestaurantResponseDto findRestaurantById(Long id);

    PageResponseDto<RestaurantSummaryResponseDto> findAllRestaurants(Integer pageNumber, Integer pageSize);
}
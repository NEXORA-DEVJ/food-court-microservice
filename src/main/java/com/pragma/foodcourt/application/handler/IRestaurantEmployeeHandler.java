package com.pragma.foodcourt.application.handler;

import com.pragma.foodcourt.application.dto.request.AssignEmployeeRequestDto;
import com.pragma.foodcourt.application.dto.response.RestaurantEmployeeResponseDto;

public interface IRestaurantEmployeeHandler {

    RestaurantEmployeeResponseDto assignEmployee(Long restaurantId, AssignEmployeeRequestDto assignEmployeeRequestDto);
}
package com.pragma.foodcourt.application.handler.impl;

import com.pragma.foodcourt.application.dto.request.AssignEmployeeRequestDto;
import com.pragma.foodcourt.application.dto.response.RestaurantEmployeeResponseDto;
import com.pragma.foodcourt.application.handler.IRestaurantEmployeeHandler;
import com.pragma.foodcourt.application.mapper.IRestaurantEmployeeResponseMapper;
import com.pragma.foodcourt.domain.api.IRestaurantEmployeeServicePort;
import com.pragma.foodcourt.domain.model.RestaurantEmployee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RestaurantEmployeeHandler implements IRestaurantEmployeeHandler {

    private final IRestaurantEmployeeServicePort restaurantEmployeeServicePort;
    private final IRestaurantEmployeeResponseMapper restaurantEmployeeResponseMapper;

    @Override
    public RestaurantEmployeeResponseDto assignEmployee(Long restaurantId,
                                                        AssignEmployeeRequestDto assignEmployeeRequestDto) {

        RestaurantEmployee assignedEmployee = restaurantEmployeeServicePort.assignEmployee(
                restaurantId, assignEmployeeRequestDto.getEmployeeId());

        return restaurantEmployeeResponseMapper.toResponseDto(assignedEmployee);
    }
}
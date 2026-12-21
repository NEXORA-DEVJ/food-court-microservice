package com.pragma.foodcourt.application.handler.impl;

import com.pragma.foodcourt.application.dto.request.AssignEmployeeRequestDto;
import com.pragma.foodcourt.application.dto.response.RestaurantEmployeeResponseDto;
import com.pragma.foodcourt.application.mapper.IRestaurantEmployeeResponseMapper;
import com.pragma.foodcourt.domain.api.IRestaurantEmployeeServicePort;
import com.pragma.foodcourt.domain.model.RestaurantEmployee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantEmployeeHandlerTest {

    private static final Long RESTAURANT_ID = 3L;
    private static final Long EMPLOYEE_ID = 7L;

    @Mock
    private IRestaurantEmployeeServicePort restaurantEmployeeServicePort;

    @Mock
    private IRestaurantEmployeeResponseMapper restaurantEmployeeResponseMapper;

    @InjectMocks
    private RestaurantEmployeeHandler restaurantEmployeeHandler;

    @Test
    void shouldAssignEmployeeAndMapTheResult() {

        AssignEmployeeRequestDto requestDto = new AssignEmployeeRequestDto();
        requestDto.setEmployeeId(EMPLOYEE_ID);
        RestaurantEmployee assignedEmployee = new RestaurantEmployee(RESTAURANT_ID, EMPLOYEE_ID);
        RestaurantEmployeeResponseDto expectedResponse = new RestaurantEmployeeResponseDto();
        when(restaurantEmployeeServicePort.assignEmployee(RESTAURANT_ID, EMPLOYEE_ID)).thenReturn(assignedEmployee);
        when(restaurantEmployeeResponseMapper.toResponseDto(assignedEmployee)).thenReturn(expectedResponse);

        RestaurantEmployeeResponseDto actualResponse = restaurantEmployeeHandler.assignEmployee(RESTAURANT_ID, requestDto);

        assertSame(expectedResponse, actualResponse);
        verify(restaurantEmployeeServicePort, times(1)).assignEmployee(RESTAURANT_ID, EMPLOYEE_ID);
    }
}
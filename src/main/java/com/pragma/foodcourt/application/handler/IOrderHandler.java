package com.pragma.foodcourt.application.handler;

import com.pragma.foodcourt.application.dto.request.CreateOrderRequestDto;
import com.pragma.foodcourt.application.dto.response.OrderResponseDto;

public interface IOrderHandler {

    OrderResponseDto createOrder(CreateOrderRequestDto createOrderRequestDto);
}
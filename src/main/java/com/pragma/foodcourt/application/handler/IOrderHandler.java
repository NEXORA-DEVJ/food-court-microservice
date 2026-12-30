package com.pragma.foodcourt.application.handler;

import com.pragma.foodcourt.application.dto.request.CreateOrderRequestDto;
import com.pragma.foodcourt.application.dto.request.DeliverOrderRequestDto;
import com.pragma.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.domain.model.OrderStatus;

public interface IOrderHandler {

    OrderResponseDto createOrder(CreateOrderRequestDto createOrderRequestDto);

    PageResponseDto<OrderResponseDto> findOrdersByStatus(OrderStatus status, Integer pageNumber, Integer pageSize);

    OrderResponseDto assignOrder(Long orderId);

    OrderResponseDto cancelOrder(Long orderId);

    OrderResponseDto markOrderAsReady(Long orderId);

    OrderResponseDto deliverOrder(Long orderId, DeliverOrderRequestDto deliverOrderRequestDto);
}
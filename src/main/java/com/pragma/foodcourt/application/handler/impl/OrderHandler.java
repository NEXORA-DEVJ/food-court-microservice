package com.pragma.foodcourt.application.handler.impl;

import com.pragma.foodcourt.application.dto.request.CreateOrderRequestDto;
import com.pragma.foodcourt.application.dto.request.DeliverOrderRequestDto;
import com.pragma.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.handler.IOrderHandler;
import com.pragma.foodcourt.application.mapper.IOrderRequestMapper;
import com.pragma.foodcourt.application.mapper.IOrderResponseMapper;
import com.pragma.foodcourt.domain.api.IOrderDeliveryServicePort;
import com.pragma.foodcourt.domain.api.IOrderServicePort;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.model.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderHandler implements IOrderHandler {

    private final IOrderServicePort orderServicePort;
    private final IOrderDeliveryServicePort orderDeliveryServicePort;
    private final IOrderRequestMapper orderRequestMapper;
    private final IOrderResponseMapper orderResponseMapper;

    @Override
    public OrderResponseDto createOrder(CreateOrderRequestDto createOrderRequestDto) {

        Order order = orderRequestMapper.toOrder(createOrderRequestDto);
        Order createdOrder = orderServicePort.createOrder(order);
        return orderResponseMapper.toResponseDto(createdOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<OrderResponseDto> findOrdersByStatus(OrderStatus status, Integer pageNumber, Integer pageSize) {

        PageResult<Order> orderPage = orderServicePort.findOrdersByStatus(status, pageNumber, pageSize);

        return orderResponseMapper.toPageResponseDto(orderPage);
    }

    @Override
    public OrderResponseDto assignOrder(Long orderId) {

        Order assignedOrder = orderServicePort.assignOrder(orderId);

        return orderResponseMapper.toResponseDto(assignedOrder);
    }

    @Override
    public OrderResponseDto cancelOrder(Long orderId) {

        Order cancelledOrder = orderServicePort.cancelOrder(orderId);

        return orderResponseMapper.toResponseDto(cancelledOrder);
    }

    @Override
    public OrderResponseDto markOrderAsReady(Long orderId) {

        Order readyOrder = orderDeliveryServicePort.markOrderAsReady(orderId);

        return orderResponseMapper.toResponseDto(readyOrder);
    }

    @Override
    public OrderResponseDto deliverOrder(Long orderId, DeliverOrderRequestDto deliverOrderRequestDto) {

        Order deliveredOrder = orderDeliveryServicePort.deliverOrder(orderId, deliverOrderRequestDto.getPin());

        return orderResponseMapper.toResponseDto(deliveredOrder);
    }
}
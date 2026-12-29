package com.pragma.foodcourt.application.handler.impl;

import com.pragma.foodcourt.application.dto.request.CreateOrderRequestDto;
import com.pragma.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.foodcourt.application.mapper.IOrderRequestMapper;
import com.pragma.foodcourt.application.mapper.IOrderResponseMapper;
import com.pragma.foodcourt.domain.api.IOrderServicePort;
import com.pragma.foodcourt.domain.exception.OrderInProcessException;
import com.pragma.foodcourt.domain.model.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderHandlerTest {

    @Mock
    private IOrderServicePort orderServicePort;

    @Mock
    private IOrderRequestMapper orderRequestMapper;

    @Mock
    private IOrderResponseMapper orderResponseMapper;

    @InjectMocks
    private OrderHandler orderHandler;

    @Test
    void shouldOrchestrateOrderCreationSuccessfully() {

        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        Order mappedOrder = new Order();
        Order createdOrder = new Order();
        OrderResponseDto expectedResponse = new OrderResponseDto();
        when(orderRequestMapper.toOrder(requestDto)).thenReturn(mappedOrder);
        when(orderServicePort.createOrder(mappedOrder)).thenReturn(createdOrder);
        when(orderResponseMapper.toResponseDto(createdOrder)).thenReturn(expectedResponse);

        OrderResponseDto actualResponse = orderHandler.createOrder(requestDto);

        assertSame(expectedResponse, actualResponse);
        verify(orderServicePort, times(1)).createOrder(mappedOrder);
    }

    @Test
    void shouldNotMapResponseWhenOrderCannotBeCreated() {

        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        Order mappedOrder = new Order();
        when(orderRequestMapper.toOrder(requestDto)).thenReturn(mappedOrder);
        when(orderServicePort.createOrder(mappedOrder))
                .thenThrow(new OrderInProcessException("Client already has an order in process"));

        assertThrows(OrderInProcessException.class, () -> orderHandler.createOrder(requestDto));

        verify(orderResponseMapper, never()).toResponseDto(any(Order.class));
    }
}
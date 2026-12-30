package com.pragma.foodcourt.application.handler.impl;

import com.pragma.foodcourt.application.dto.request.CreateOrderRequestDto;
import com.pragma.foodcourt.application.dto.request.DeliverOrderRequestDto;
import com.pragma.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.mapper.IOrderRequestMapper;
import com.pragma.foodcourt.application.mapper.IOrderResponseMapper;
import com.pragma.foodcourt.domain.api.IOrderDeliveryServicePort;
import com.pragma.foodcourt.domain.api.IOrderServicePort;
import com.pragma.foodcourt.domain.exception.OrderInProcessException;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.model.PageResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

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
    private IOrderDeliveryServicePort orderDeliveryServicePort;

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
    void shouldListOrdersByStatusAndMapThePage() {

        PageResult<Order> orderPage = new PageResult<>(List.of(new Order()), 0, 10, 1, 1);
        PageResponseDto<OrderResponseDto> expectedResponse = new PageResponseDto<>();
        when(orderServicePort.findOrdersByStatus(OrderStatus.PENDING, 0, 10)).thenReturn(orderPage);
        when(orderResponseMapper.toPageResponseDto(orderPage)).thenReturn(expectedResponse);

        PageResponseDto<OrderResponseDto> actualResponse = orderHandler.findOrdersByStatus(OrderStatus.PENDING, 0, 10);

        assertSame(expectedResponse, actualResponse);
        verify(orderServicePort, times(1)).findOrdersByStatus(OrderStatus.PENDING, 0, 10);
    }

    @Test
    void shouldAssignOrderAndMapTheResult() {

        Order assignedOrder = new Order();
        OrderResponseDto expectedResponse = new OrderResponseDto();
        when(orderServicePort.assignOrder(30L)).thenReturn(assignedOrder);
        when(orderResponseMapper.toResponseDto(assignedOrder)).thenReturn(expectedResponse);

        OrderResponseDto actualResponse = orderHandler.assignOrder(30L);

        assertSame(expectedResponse, actualResponse);
        verify(orderServicePort, times(1)).assignOrder(30L);
    }

    @Test
    void shouldMarkOrderAsReadyAndMapTheResult() {

        Order readyOrder = new Order();
        OrderResponseDto expectedResponse = new OrderResponseDto();
        when(orderDeliveryServicePort.markOrderAsReady(30L)).thenReturn(readyOrder);
        when(orderResponseMapper.toResponseDto(readyOrder)).thenReturn(expectedResponse);

        OrderResponseDto actualResponse = orderHandler.markOrderAsReady(30L);

        assertSame(expectedResponse, actualResponse);
        verify(orderDeliveryServicePort, times(1)).markOrderAsReady(30L);
    }

    @Test
    void shouldDeliverOrderWithTheRequestedPinAndMapTheResult() {

        DeliverOrderRequestDto requestDto = new DeliverOrderRequestDto();
        requestDto.setPin("012345");
        Order deliveredOrder = new Order();
        OrderResponseDto expectedResponse = new OrderResponseDto();
        when(orderDeliveryServicePort.deliverOrder(30L, "012345")).thenReturn(deliveredOrder);
        when(orderResponseMapper.toResponseDto(deliveredOrder)).thenReturn(expectedResponse);

        OrderResponseDto actualResponse = orderHandler.deliverOrder(30L, requestDto);

        assertSame(expectedResponse, actualResponse);
        verify(orderDeliveryServicePort, times(1)).deliverOrder(30L, "012345");
    }

    @Test
    void shouldCancelOrderAndMapTheResult() {

        Order cancelledOrder = new Order();
        OrderResponseDto expectedResponse = new OrderResponseDto();
        when(orderServicePort.cancelOrder(30L)).thenReturn(cancelledOrder);
        when(orderResponseMapper.toResponseDto(cancelledOrder)).thenReturn(expectedResponse);

        OrderResponseDto actualResponse = orderHandler.cancelOrder(30L);

        assertSame(expectedResponse, actualResponse);
        verify(orderServicePort, times(1)).cancelOrder(30L);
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
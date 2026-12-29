package com.pragma.foodcourt.application.mapper;

import com.pragma.foodcourt.application.dto.request.CreateOrderRequestDto;
import com.pragma.foodcourt.application.dto.request.OrderDishRequestDto;
import com.pragma.foodcourt.domain.model.Order;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class IOrderRequestMapperTest {

    private final IOrderRequestMapper orderRequestMapper = Mappers.getMapper(IOrderRequestMapper.class);

    @Test
    void shouldMapRestaurantAndDishesLeavingServerFieldsEmpty() {

        OrderDishRequestDto dishRequest = new OrderDishRequestDto();
        dishRequest.setDishId(10L);
        dishRequest.setQuantity(2);
        CreateOrderRequestDto requestDto = new CreateOrderRequestDto();
        requestDto.setRestaurantId(1L);
        requestDto.setDishes(List.of(dishRequest));

        Order order = orderRequestMapper.toOrder(requestDto);

        assertEquals(1L, order.getRestaurantId());
        assertEquals(10L, order.getDishes().getFirst().getDishId());
        assertEquals(2, order.getDishes().getFirst().getQuantity());
        assertNull(order.getClientId());
        assertNull(order.getStatus());
        assertNull(order.getDate());
    }
}
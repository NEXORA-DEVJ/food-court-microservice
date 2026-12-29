package com.pragma.foodcourt.application.mapper;

import com.pragma.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderDish;
import com.pragma.foodcourt.domain.model.OrderStatus;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class IOrderResponseMapperTest {

    private final IOrderResponseMapper orderResponseMapper = Mappers.getMapper(IOrderResponseMapper.class);

    @Test
    void shouldMapEveryFieldOfTheOrderIncludingItsDishes() {

        LocalDateTime date = LocalDateTime.of(2026, 12, 22, 12, 30);
        Order order = new Order();
        order.setId(15L);
        order.setClientId(9L);
        order.setRestaurantId(1L);
        order.setDate(date);
        order.setStatus(OrderStatus.PENDING);
        order.setDishes(List.of(new OrderDish(10L, 2)));

        OrderResponseDto response = orderResponseMapper.toResponseDto(order);

        assertEquals(15L, response.getId());
        assertEquals(9L, response.getClientId());
        assertEquals(1L, response.getRestaurantId());
        assertEquals(date, response.getDate());
        assertEquals(OrderStatus.PENDING, response.getStatus());
        assertNull(response.getEmployeeId());
        assertEquals(10L, response.getDishes().getFirst().getDishId());
        assertEquals(2, response.getDishes().getFirst().getQuantity());
    }
}
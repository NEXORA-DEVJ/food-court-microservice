package com.pragma.foodcourt.infrastructure.output.jpa.mapper;

import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderDish;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.DishEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.OrderDishEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.OrderEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IOrderEntityMapperTest {

    private final IOrderEntityMapper orderEntityMapper = Mappers.getMapper(IOrderEntityMapper.class);

    @Test
    void shouldMapOrderEntityWithRestaurantIdAndDishes() {

        RestaurantEntity restaurantEntity = new RestaurantEntity();
        restaurantEntity.setId(1L);
        DishEntity dishEntity = new DishEntity();
        dishEntity.setId(10L);
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setId(5L);
        orderEntity.setClientId(9L);
        orderEntity.setDate(LocalDateTime.of(2026, 12, 22, 12, 30));
        orderEntity.setStatus(OrderStatus.PENDING);
        orderEntity.setRestaurant(restaurantEntity);
        OrderDishEntity orderDishEntity = new OrderDishEntity();
        orderDishEntity.setOrder(orderEntity);
        orderDishEntity.setDish(dishEntity);
        orderDishEntity.setQuantity(2);
        orderEntity.getDishes().add(orderDishEntity);

        Order order = orderEntityMapper.toOrder(orderEntity);

        assertEquals(5L, order.getId());
        assertEquals(9L, order.getClientId());
        assertEquals(1L, order.getRestaurantId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertNull(order.getEmployeeId());
        assertEquals(10L, order.getDishes().getFirst().getDishId());
        assertEquals(2, order.getDishes().getFirst().getQuantity());
    }

    @Test
    void shouldMapOrderToEntityWithoutRestaurantNorDishes() {

        Order order = new Order();
        order.setClientId(9L);
        order.setRestaurantId(1L);
        order.setStatus(OrderStatus.PENDING);
        order.setDishes(List.of(new OrderDish(10L, 2)));

        OrderEntity orderEntity = orderEntityMapper.toEntity(order);

        assertEquals(9L, orderEntity.getClientId());
        assertEquals(OrderStatus.PENDING, orderEntity.getStatus());
        assertNull(orderEntity.getRestaurant());
        assertTrue(orderEntity.getDishes().isEmpty());
    }
}
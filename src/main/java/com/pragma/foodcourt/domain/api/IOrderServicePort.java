package com.pragma.foodcourt.domain.api;

import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.model.PageResult;

public interface IOrderServicePort {

    Order createOrder(Order order);

    PageResult<Order> findOrdersByStatus(OrderStatus status, Integer pageNumber, Integer pageSize);

    Order assignOrder(Long orderId);

    Order cancelOrder(Long orderId);
}
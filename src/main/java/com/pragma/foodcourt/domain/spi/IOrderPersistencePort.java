package com.pragma.foodcourt.domain.spi;

import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.model.PageResult;

import java.util.List;
import java.util.Optional;

public interface IOrderPersistencePort {

    Order saveOrder(Order order);

    Optional<Order> findById(Long id);

    Order updateOrder(Order order);

    boolean existsByClientIdAndStatusIn(Long clientId, List<OrderStatus> statuses);

    PageResult<Order> findByRestaurantAndStatus(Long restaurantId, OrderStatus status, int pageNumber, int pageSize);
}
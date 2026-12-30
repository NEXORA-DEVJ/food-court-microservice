package com.pragma.foodcourt.domain.spi;

import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderStatus;

public interface IOrderTracePort {

    void registerStatusChange(Order order, OrderStatus previousStatus);
}
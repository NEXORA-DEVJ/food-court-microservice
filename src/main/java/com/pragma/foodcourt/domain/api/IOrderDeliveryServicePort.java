package com.pragma.foodcourt.domain.api;

import com.pragma.foodcourt.domain.model.Order;

public interface IOrderDeliveryServicePort {

    Order markOrderAsReady(Long orderId);
}
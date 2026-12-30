package com.pragma.foodcourt.infrastructure.output.feign.dto;

import com.pragma.foodcourt.domain.model.OrderStatus;

public record OrderTraceFeignRequestDto(
        Long orderId,
        Long clientId,
        Long restaurantId,
        OrderStatus previousStatus,
        OrderStatus newStatus
) {
}
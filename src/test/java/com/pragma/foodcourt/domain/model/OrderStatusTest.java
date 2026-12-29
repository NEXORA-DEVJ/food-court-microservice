package com.pragma.foodcourt.domain.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class OrderStatusTest {

    @Test
    void shouldConsiderPendingInPreparationAndReadyAsInProcess() {

        assertEquals(
                List.of(OrderStatus.PENDING, OrderStatus.IN_PREPARATION, OrderStatus.READY),
                OrderStatus.inProcessStatuses()
        );
    }

    @Test
    void shouldNotConsiderDeliveredOrCancelledAsInProcess() {

        assertFalse(OrderStatus.DELIVERED.isInProcess());
        assertFalse(OrderStatus.CANCELLED.isInProcess());
    }
}
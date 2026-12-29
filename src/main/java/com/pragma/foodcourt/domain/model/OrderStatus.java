package com.pragma.foodcourt.domain.model;

import java.util.Arrays;
import java.util.List;

public enum OrderStatus {

    PENDING(true),
    IN_PREPARATION(true),
    READY(true),
    DELIVERED(false),
    CANCELLED(false);

    private final boolean inProcess;

    OrderStatus(boolean inProcess) {
        this.inProcess = inProcess;
    }

    public boolean isInProcess() {
        return inProcess;
    }

    public static List<OrderStatus> inProcessStatuses() {
        return Arrays.stream(values())
                .filter(OrderStatus::isInProcess)
                .toList();
    }
}
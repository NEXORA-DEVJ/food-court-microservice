package com.pragma.foodcourt.application.dto.response;

import com.pragma.foodcourt.domain.model.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderResponseDto {

    @Schema(description = "Order identifier", example = "15")
    private Long id;

    @Schema(description = "Client who placed the order", example = "9")
    private Long clientId;

    @Schema(description = "Restaurant the order belongs to", example = "1")
    private Long restaurantId;

    @Schema(description = "Date and time the order was placed (America/Bogota)", example = "2026-12-22T12:30:00")
    private LocalDateTime date;

    @Schema(description = "Current status of the order", example = "PENDING")
    private OrderStatus status;

    @Schema(description = "Employee in charge of the order, empty until an employee takes it", example = "null")
    private Long employeeId;

    @Schema(description = "Dishes of the order with their quantities")
    private List<OrderDishResponseDto> dishes;
}
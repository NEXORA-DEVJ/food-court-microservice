package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.request.CreateOrderRequestDto;
import com.pragma.foodcourt.application.dto.request.DeliverOrderRequestDto;
import com.pragma.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.handler.IOrderHandler;
import com.pragma.foodcourt.domain.model.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ORDERS)
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Endpoints for placing and managing orders")
public class OrderRestController {

    private final IOrderHandler orderHandler;

    @Operation(summary = "Place an order with dishes of a single restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created in PENDING status"),
            @ApiResponse(responseCode = "400", description = "Invalid data, disabled dish or dish from another restaurant"),
            @ApiResponse(responseCode = "404", description = "Restaurant or dish not found"),
            @ApiResponse(responseCode = "409", description = "Client already has an order in process")
    })
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(
            @Valid @RequestBody CreateOrderRequestDto createOrderRequestDto
    ) {
        OrderResponseDto createdOrder = orderHandler.createOrder(createOrderRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    @Operation(summary = "List the orders of the employee's restaurant filtered by status, paginated")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page of orders, empty content when there are none"),
            @ApiResponse(responseCode = "400", description = "Missing or invalid status, page number or page size"),
            @ApiResponse(responseCode = "403", description = "Employee is not assigned to any restaurant")
    })
    @GetMapping
    public ResponseEntity<PageResponseDto<OrderResponseDto>> findOrdersByStatus(
            @RequestParam OrderStatus status,
            @RequestParam(name = PaginationParams.PAGE, defaultValue = PaginationParams.DEFAULT_PAGE) Integer page,
            @RequestParam(name = PaginationParams.SIZE, defaultValue = PaginationParams.DEFAULT_SIZE) Integer size
    ) {
        return ResponseEntity.ok(orderHandler.findOrdersByStatus(status, page, size));
    }

    @Operation(summary = "Assign a pending order to the authenticated employee and move it to IN_PREPARATION")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order assigned and in preparation"),
            @ApiResponse(responseCode = "400", description = "Invalid order id"),
            @ApiResponse(responseCode = "403", description = "Order of another restaurant or employee without restaurant"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "409", description = "Order is not pending anymore")
    })
    @PatchMapping(ApiPaths.ASSIGN_SEGMENT)
    public ResponseEntity<OrderResponseDto> assignOrder(@PathVariable Long id) {

        return ResponseEntity.ok(orderHandler.assignOrder(id));
    }

    @Operation(summary = "Mark an order as READY and send the security PIN to the client by SMS")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order ready and client notified"),
            @ApiResponse(responseCode = "400", description = "Invalid order id"),
            @ApiResponse(responseCode = "403", description = "Order is assigned to another employee"),
            @ApiResponse(responseCode = "404", description = "Order or client not found"),
            @ApiResponse(responseCode = "409", description = "Order is not in preparation"),
            @ApiResponse(responseCode = "503", description = "Users or messaging service is not available")
    })
    @PatchMapping(ApiPaths.READY_SEGMENT)
    public ResponseEntity<OrderResponseDto> markOrderAsReady(@PathVariable Long id) {

        return ResponseEntity.ok(orderHandler.markOrderAsReady(id));
    }

    @Operation(summary = "Deliver a READY order with the PIN that the client received")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order delivered"),
            @ApiResponse(responseCode = "400", description = "Invalid order id, or missing or incorrect PIN"),
            @ApiResponse(responseCode = "403", description = "Order belongs to another restaurant"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "409", description = "Order is not ready")
    })
    @PatchMapping(ApiPaths.DELIVER_SEGMENT)
    public ResponseEntity<OrderResponseDto> deliverOrder(
            @PathVariable Long id,
            @Valid @RequestBody DeliverOrderRequestDto deliverOrderRequestDto
    ) {

        return ResponseEntity.ok(orderHandler.deliverOrder(id, deliverOrderRequestDto));
    }

    @Operation(summary = "Cancel an own PENDING order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order cancelled"),
            @ApiResponse(responseCode = "400", description = "Invalid order id"),
            @ApiResponse(responseCode = "403", description = "Order belongs to another client"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "409", description = "Order is no longer pending")
    })
    @PatchMapping(ApiPaths.CANCEL_SEGMENT)
    public ResponseEntity<OrderResponseDto> cancelOrder(@PathVariable Long id) {

        return ResponseEntity.ok(orderHandler.cancelOrder(id));
    }
}
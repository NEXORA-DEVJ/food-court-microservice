package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.request.CreateOrderRequestDto;
import com.pragma.foodcourt.application.dto.request.DeliverOrderRequestDto;
import com.pragma.foodcourt.application.dto.request.OrderDishRequestDto;
import com.pragma.foodcourt.application.dto.response.OrderDishResponseDto;
import com.pragma.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.handler.IOrderHandler;
import com.pragma.foodcourt.domain.exception.EmployeeWithoutRestaurantException;
import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.exception.IncorrectOrderPinException;
import com.pragma.foodcourt.domain.exception.NotAssignedEmployeeException;
import com.pragma.foodcourt.domain.exception.NotOrderClientException;
import com.pragma.foodcourt.domain.exception.OrderFromAnotherRestaurantException;
import com.pragma.foodcourt.domain.exception.OrderInProcessException;
import com.pragma.foodcourt.domain.exception.OrderNotCancellableException;
import com.pragma.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.foodcourt.domain.exception.OrderNotInPreparationException;
import com.pragma.foodcourt.domain.exception.OrderNotPendingException;
import com.pragma.foodcourt.domain.exception.OrderNotReadyException;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.infrastructure.exceptionhandler.ControllerAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OrderRestControllerTest {

    private static final String ORDERS_URL = "/api/v1/orders";
    private static final String ORDER_ASSIGNMENT_URL = "/api/v1/orders/{id}/assign";
    private static final String ORDER_READY_URL = "/api/v1/orders/{id}/ready";
    private static final String ORDER_DELIVERY_URL = "/api/v1/orders/{id}/deliver";
    private static final String PIN_BODY = "{\"pin\": \"012345\"}";
    private static final String ORDER_CANCELLATION_URL = "/api/v1/orders/{id}/cancel";
    private static final Long ORDER_ID = 15L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long DISH_ID = 10L;

    @Mock
    private IOrderHandler orderHandler;

    @InjectMocks
    private OrderRestController orderRestController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private CreateOrderRequestDto requestDto;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(orderRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
        objectMapper = new ObjectMapper();

        OrderDishRequestDto dishRequest = new OrderDishRequestDto();
        dishRequest.setDishId(DISH_ID);
        dishRequest.setQuantity(2);
        requestDto = new CreateOrderRequestDto();
        requestDto.setRestaurantId(RESTAURANT_ID);
        requestDto.setDishes(List.of(dishRequest));
    }

    @Test
    void shouldReturnCreatedWithPendingOrder() throws Exception {

        when(orderHandler.createOrder(any(CreateOrderRequestDto.class))).thenReturn(buildOrderResponse());

        mockMvc.perform(post(ORDERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.dishes[0].dishId").value(DISH_ID))
                .andExpect(jsonPath("$.dishes[0].quantity").value(2));
    }

    @Test
    void shouldReturnBadRequestWhenRestaurantIdIsMissing() throws Exception {

        requestDto.setRestaurantId(null);

        mockMvc.perform(post(ORDERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("restaurantId: Restaurant id is required"));

        verifyNoInteractions(orderHandler);
    }

    @Test
    void shouldReturnBadRequestWhenOrderHasNoDishes() throws Exception {

        requestDto.setDishes(List.of());

        mockMvc.perform(post(ORDERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("dishes: At least one dish is required"));

        verifyNoInteractions(orderHandler);
    }

    @Test
    void shouldReturnBadRequestWhenDishQuantityIsMissing() throws Exception {

        requestDto.getDishes().getFirst().setQuantity(null);

        mockMvc.perform(post(ORDERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("dishes[0].quantity: Quantity is required"));

        verifyNoInteractions(orderHandler);
    }

    @Test
    void shouldReturnConflictWhenClientAlreadyHasAnOrderInProcess() throws Exception {

        when(orderHandler.createOrder(any(CreateOrderRequestDto.class)))
                .thenThrow(new OrderInProcessException("Client already has an order in process"));

        mockMvc.perform(post(ORDERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Client already has an order in process"));
    }

    @Test
    void shouldReturnOkWithPageOfOrdersFilteredByStatus() throws Exception {

        PageResponseDto<OrderResponseDto> page = new PageResponseDto<>();
        page.setContent(List.of(buildOrderResponse()));
        page.setPageNumber(1);
        page.setPageSize(5);
        page.setTotalElements(6);
        page.setTotalPages(2);
        when(orderHandler.findOrdersByStatus(OrderStatus.PENDING, 1, 5)).thenReturn(page);

        mockMvc.perform(get(ORDERS_URL)
                        .param("status", "PENDING")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(15))
                .andExpect(jsonPath("$.content[0].dishes[0].quantity").value(2))
                .andExpect(jsonPath("$.pageNumber").value(1))
                .andExpect(jsonPath("$.totalElements").value(6));
    }

    @Test
    void shouldUseDefaultPaginationWhenOnlyStatusIsGiven() throws Exception {

        when(orderHandler.findOrdersByStatus(OrderStatus.READY, 0, 10)).thenReturn(new PageResponseDto<>());

        mockMvc.perform(get(ORDERS_URL).param("status", "READY"))
                .andExpect(status().isOk());

        verify(orderHandler, times(1)).findOrdersByStatus(OrderStatus.READY, 0, 10);
    }

    @Test
    void shouldReturnBadRequestWhenStatusIsMissing() throws Exception {

        mockMvc.perform(get(ORDERS_URL))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(orderHandler);
    }

    @Test
    void shouldReturnBadRequestWhenStatusIsNotAValidOne() throws Exception {

        mockMvc.perform(get(ORDERS_URL).param("status", "COOKING"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid path or query parameter format"));

        verifyNoInteractions(orderHandler);
    }

    @Test
    void shouldReturnForbiddenWhenEmployeeHasNoRestaurant() throws Exception {

        when(orderHandler.findOrdersByStatus(OrderStatus.PENDING, 0, 10))
                .thenThrow(new EmployeeWithoutRestaurantException("Employee is not assigned to any restaurant"));

        mockMvc.perform(get(ORDERS_URL).param("status", "PENDING"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Employee is not assigned to any restaurant"));
    }

    @Test
    void shouldReturnOkWithAssignedOrder() throws Exception {

        OrderResponseDto assignedOrder = buildOrderResponse();
        assignedOrder.setStatus(OrderStatus.IN_PREPARATION);
        assignedOrder.setEmployeeId(20L);
        when(orderHandler.assignOrder(ORDER_ID)).thenReturn(assignedOrder);

        mockMvc.perform(patch(ORDER_ASSIGNMENT_URL, ORDER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.status").value("IN_PREPARATION"))
                .andExpect(jsonPath("$.employeeId").value(20));

        verify(orderHandler, times(1)).assignOrder(ORDER_ID);
    }

    @Test
    void shouldReturnConflictWhenOrderIsNotPending() throws Exception {

        when(orderHandler.assignOrder(ORDER_ID))
                .thenThrow(new OrderNotPendingException("Only pending orders can be assigned"));

        mockMvc.perform(patch(ORDER_ASSIGNMENT_URL, ORDER_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Only pending orders can be assigned"));
    }

    @Test
    void shouldReturnForbiddenWhenOrderBelongsToAnotherRestaurant() throws Exception {

        when(orderHandler.assignOrder(ORDER_ID))
                .thenThrow(new OrderFromAnotherRestaurantException("Order belongs to another restaurant"));

        mockMvc.perform(patch(ORDER_ASSIGNMENT_URL, ORDER_ID))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Order belongs to another restaurant"));
    }

    @Test
    void shouldReturnNotFoundWhenOrderToAssignDoesNotExist() throws Exception {

        when(orderHandler.assignOrder(99L))
                .thenThrow(new OrderNotFoundException("Order with id 99 was not found"));

        mockMvc.perform(patch(ORDER_ASSIGNMENT_URL, 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order with id 99 was not found"));
    }

    @Test
    void shouldReturnBadRequestWhenOrderIdIsNotANumber() throws Exception {

        mockMvc.perform(patch(ORDER_ASSIGNMENT_URL, "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid path or query parameter format"));

        verifyNoInteractions(orderHandler);
    }

    @Test
    void shouldReturnOkWithReadyOrderAndWithoutThePin() throws Exception {

        OrderResponseDto readyOrder = buildOrderResponse();
        readyOrder.setStatus(OrderStatus.READY);
        when(orderHandler.markOrderAsReady(ORDER_ID)).thenReturn(readyOrder);

        mockMvc.perform(patch(ORDER_READY_URL, ORDER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.pin").doesNotExist());
    }

    @Test
    void shouldReturnForbiddenWhenEmployeeIsNotTheAssignedOne() throws Exception {

        when(orderHandler.markOrderAsReady(ORDER_ID)).thenThrow(new NotAssignedEmployeeException(
                "Only the employee assigned to the order can mark it as ready"));

        mockMvc.perform(patch(ORDER_READY_URL, ORDER_ID))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message")
                        .value("Only the employee assigned to the order can mark it as ready"));
    }

    @Test
    void shouldReturnConflictWhenOrderIsNotInPreparation() throws Exception {

        when(orderHandler.markOrderAsReady(ORDER_ID)).thenThrow(new OrderNotInPreparationException(
                "Only orders in preparation can be marked as ready"));

        mockMvc.perform(patch(ORDER_READY_URL, ORDER_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Only orders in preparation can be marked as ready"));
    }

    @Test
    void shouldReturnServiceUnavailableWhenSmsCannotBeSent() throws Exception {

        when(orderHandler.markOrderAsReady(ORDER_ID))
                .thenThrow(new ExternalServiceException("Error communicating with messaging service"));

        mockMvc.perform(patch(ORDER_READY_URL, ORDER_ID))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Error communicating with messaging service"));
    }

    @Test
    void shouldReturnOkWithDeliveredOrder() throws Exception {

        OrderResponseDto deliveredOrder = buildOrderResponse();
        deliveredOrder.setStatus(OrderStatus.DELIVERED);
        when(orderHandler.deliverOrder(eq(ORDER_ID), any(DeliverOrderRequestDto.class))).thenReturn(deliveredOrder);

        mockMvc.perform(patch(ORDER_DELIVERY_URL, ORDER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PIN_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));
    }

    @Test
    void shouldReturnBadRequestWhenPinIsBlank() throws Exception {

        mockMvc.perform(patch(ORDER_DELIVERY_URL, ORDER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pin\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("pin: PIN is required"));

        verifyNoInteractions(orderHandler);
    }

    @Test
    void shouldReturnBadRequestWhenPinDoesNotMatch() throws Exception {

        when(orderHandler.deliverOrder(eq(ORDER_ID), any(DeliverOrderRequestDto.class)))
                .thenThrow(new IncorrectOrderPinException("PIN does not match the one sent to the client"));

        mockMvc.perform(patch(ORDER_DELIVERY_URL, ORDER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PIN_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("PIN does not match the one sent to the client"));
    }

    @Test
    void shouldReturnConflictWhenOrderIsNotReady() throws Exception {

        when(orderHandler.deliverOrder(eq(ORDER_ID), any(DeliverOrderRequestDto.class)))
                .thenThrow(new OrderNotReadyException("Only ready orders can be delivered"));

        mockMvc.perform(patch(ORDER_DELIVERY_URL, ORDER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PIN_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Only ready orders can be delivered"));
    }

    @Test
    void shouldReturnOkWithCancelledOrder() throws Exception {

        OrderResponseDto cancelledOrder = buildOrderResponse();
        cancelledOrder.setStatus(OrderStatus.CANCELLED);
        when(orderHandler.cancelOrder(ORDER_ID)).thenReturn(cancelledOrder);

        mockMvc.perform(patch(ORDER_CANCELLATION_URL, ORDER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void shouldReturnForbiddenWhenOrderBelongsToAnotherClient() throws Exception {

        when(orderHandler.cancelOrder(ORDER_ID))
                .thenThrow(new NotOrderClientException("Only the client who placed the order can cancel it"));

        mockMvc.perform(patch(ORDER_CANCELLATION_URL, ORDER_ID))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Only the client who placed the order can cancel it"));
    }

    @Test
    void shouldReturnConflictWithApologyWhenOrderCannotBeCancelled() throws Exception {

        when(orderHandler.cancelOrder(ORDER_ID)).thenThrow(new OrderNotCancellableException(
                "Lo sentimos, tu pedido ya está en preparación y no puede cancelarse"));

        mockMvc.perform(patch(ORDER_CANCELLATION_URL, ORDER_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse"));
    }

    private OrderResponseDto buildOrderResponse() {

        OrderDishResponseDto dishResponse = new OrderDishResponseDto();
        dishResponse.setDishId(DISH_ID);
        dishResponse.setQuantity(2);
        OrderResponseDto response = new OrderResponseDto();
        response.setId(15L);
        response.setClientId(9L);
        response.setRestaurantId(RESTAURANT_ID);
        response.setStatus(OrderStatus.PENDING);
        response.setDishes(List.of(dishResponse));
        return response;
    }
}
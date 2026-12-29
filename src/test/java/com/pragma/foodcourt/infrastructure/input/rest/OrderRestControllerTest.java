package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.request.CreateOrderRequestDto;
import com.pragma.foodcourt.application.dto.request.OrderDishRequestDto;
import com.pragma.foodcourt.application.dto.response.OrderDishResponseDto;
import com.pragma.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.foodcourt.application.handler.IOrderHandler;
import com.pragma.foodcourt.domain.exception.OrderInProcessException;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OrderRestControllerTest {

    private static final String ORDERS_URL = "/api/v1/orders";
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
package com.pragma.foodcourt.infrastructure.output.feign.adapter;

import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.infrastructure.output.feign.client.ITraceabilityFeignClient;
import com.pragma.foodcourt.infrastructure.output.feign.dto.OrderTraceFeignRequestDto;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TraceabilityFeignAdapterTest {

    private static final OrderTraceFeignRequestDto EXPECTED_REQUEST =
            new OrderTraceFeignRequestDto(30L, 9L, 5L, OrderStatus.PENDING, OrderStatus.IN_PREPARATION);

    @Mock
    private ITraceabilityFeignClient traceabilityFeignClient;

    @InjectMocks
    private TraceabilityFeignAdapter traceabilityFeignAdapter;

    @Test
    void shouldSendTheStatusChangeToTraceabilityService() {

        traceabilityFeignAdapter.registerStatusChange(buildOrder(), OrderStatus.PENDING);

        verify(traceabilityFeignClient, times(1)).registerTrace(EXPECTED_REQUEST);
    }

    @Test
    void shouldThrowExternalServiceExceptionWhenTraceabilityServiceFails() {

        Request request = Request.create(Request.HttpMethod.POST, "/api/v1/traces",
                Collections.emptyMap(), new byte[0], StandardCharsets.UTF_8, null);
        FeignException.InternalServerError serverError = new FeignException.InternalServerError(
                "Internal server error", request, new byte[0], Collections.emptyMap());
        doThrow(serverError).when(traceabilityFeignClient).registerTrace(EXPECTED_REQUEST);
        Order order = buildOrder();

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> traceabilityFeignAdapter.registerStatusChange(order, OrderStatus.PENDING)
        );

        assertEquals("Error communicating with traceability service", exception.getMessage());
    }

    private Order buildOrder() {

        Order order = new Order();
        order.setId(30L);
        order.setClientId(9L);
        order.setRestaurantId(5L);
        order.setStatus(OrderStatus.IN_PREPARATION);
        return order;
    }
}
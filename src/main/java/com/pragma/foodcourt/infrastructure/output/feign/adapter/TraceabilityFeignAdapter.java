package com.pragma.foodcourt.infrastructure.output.feign.adapter;

import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.spi.IOrderTracePort;
import com.pragma.foodcourt.infrastructure.output.feign.client.ITraceabilityFeignClient;
import com.pragma.foodcourt.infrastructure.output.feign.dto.OrderTraceFeignRequestDto;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TraceabilityFeignAdapter implements IOrderTracePort {

    private static final String COMMUNICATION_ERROR_LOG_MESSAGE = "Error communicating with traceability microservice";
    private static final String TRACEABILITY_SERVICE_UNAVAILABLE_MESSAGE = "Error communicating with traceability service";

    private final ITraceabilityFeignClient traceabilityFeignClient;

    @Override
    public void registerStatusChange(Order order, OrderStatus previousStatus) {

        OrderTraceFeignRequestDto requestDto = new OrderTraceFeignRequestDto(
                order.getId(), order.getClientId(), order.getRestaurantId(), previousStatus, order.getStatus());

        try {

            traceabilityFeignClient.registerTrace(requestDto);

        } catch (FeignException exception) {

            log.error(COMMUNICATION_ERROR_LOG_MESSAGE, exception);
            throw new ExternalServiceException(TRACEABILITY_SERVICE_UNAVAILABLE_MESSAGE);
        }
    }
}
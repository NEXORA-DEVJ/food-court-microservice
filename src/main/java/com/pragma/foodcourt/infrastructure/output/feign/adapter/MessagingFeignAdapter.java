package com.pragma.foodcourt.infrastructure.output.feign.adapter;

import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.spi.ISmsNotificationPort;
import com.pragma.foodcourt.infrastructure.output.feign.client.IMessagingFeignClient;
import com.pragma.foodcourt.infrastructure.output.feign.dto.SmsFeignRequestDto;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessagingFeignAdapter implements ISmsNotificationPort {

    private static final String COMMUNICATION_ERROR_LOG_MESSAGE = "Error communicating with messaging microservice";
    private static final String MESSAGING_SERVICE_UNAVAILABLE_MESSAGE = "Error communicating with messaging service";

    private final IMessagingFeignClient messagingFeignClient;

    @Override
    public void sendSms(String phone, String message) {

        try {

            messagingFeignClient.sendSms(new SmsFeignRequestDto(phone, message));

        } catch (FeignException exception) {

            log.error(COMMUNICATION_ERROR_LOG_MESSAGE, exception);
            throw new ExternalServiceException(MESSAGING_SERVICE_UNAVAILABLE_MESSAGE);
        }
    }
}
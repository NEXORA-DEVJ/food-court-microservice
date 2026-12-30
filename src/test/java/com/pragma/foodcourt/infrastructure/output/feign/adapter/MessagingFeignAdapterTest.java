package com.pragma.foodcourt.infrastructure.output.feign.adapter;

import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.infrastructure.output.feign.client.IMessagingFeignClient;
import com.pragma.foodcourt.infrastructure.output.feign.dto.SmsFeignRequestDto;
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
class MessagingFeignAdapterTest {

    private static final String PHONE = "+573001112233";
    private static final String MESSAGE = "Your order is ready";

    @Mock
    private IMessagingFeignClient messagingFeignClient;

    @InjectMocks
    private MessagingFeignAdapter messagingFeignAdapter;

    @Test
    void shouldSendPhoneAndMessageToMessagingService() {

        messagingFeignAdapter.sendSms(PHONE, MESSAGE);

        verify(messagingFeignClient, times(1)).sendSms(new SmsFeignRequestDto(PHONE, MESSAGE));
    }

    @Test
    void shouldThrowExternalServiceExceptionWhenMessagingServiceFails() {

        Request request = Request.create(Request.HttpMethod.POST, "/api/v1/messages/sms",
                Collections.emptyMap(), new byte[0], StandardCharsets.UTF_8, null);
        FeignException.ServiceUnavailable unavailableException = new FeignException.ServiceUnavailable(
                "Service unavailable", request, new byte[0], Collections.emptyMap());
        doThrow(unavailableException).when(messagingFeignClient).sendSms(new SmsFeignRequestDto(PHONE, MESSAGE));

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> messagingFeignAdapter.sendSms(PHONE, MESSAGE)
        );

        assertEquals("Error communicating with messaging service", exception.getMessage());
    }
}
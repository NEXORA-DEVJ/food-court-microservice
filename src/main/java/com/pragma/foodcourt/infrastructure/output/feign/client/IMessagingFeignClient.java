package com.pragma.foodcourt.infrastructure.output.feign.client;

import com.pragma.foodcourt.infrastructure.output.feign.dto.SmsFeignRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "messaging-microservice", url = "${external.messaging-service.url}")
public interface IMessagingFeignClient {

    @PostMapping("/api/v1/messages/sms")
    void sendSms(@RequestBody SmsFeignRequestDto smsFeignRequestDto);
}
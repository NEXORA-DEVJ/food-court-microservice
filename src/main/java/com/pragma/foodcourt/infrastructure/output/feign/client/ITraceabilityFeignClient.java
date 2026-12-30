package com.pragma.foodcourt.infrastructure.output.feign.client;

import com.pragma.foodcourt.infrastructure.output.feign.dto.OrderTraceFeignRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "traceability-microservice", url = "${external.traceability-service.url}")
public interface ITraceabilityFeignClient {

    @PostMapping("/api/v1/traces")
    void registerTrace(@RequestBody OrderTraceFeignRequestDto orderTraceFeignRequestDto);
}
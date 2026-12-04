package com.pragma.foodcourt.infrastructure.output.feign.client;

import com.pragma.foodcourt.infrastructure.output.feign.dto.UserFeignResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "users-microservice", url = "${external.users-service.url}")
public interface IUserFeignClient {

    @GetMapping("/api/v1/users/{id}")
    UserFeignResponseDto findUserById(@PathVariable("id") Long id);
}
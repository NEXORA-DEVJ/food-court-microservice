package com.pragma.foodcourt.infrastructure.output.feign.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserFeignResponseDto {

    private Long id;
    private String role;
    private String phone;
}
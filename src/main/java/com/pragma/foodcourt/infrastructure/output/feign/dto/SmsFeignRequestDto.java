package com.pragma.foodcourt.infrastructure.output.feign.dto;

public record SmsFeignRequestDto(String phone, String message) {
}
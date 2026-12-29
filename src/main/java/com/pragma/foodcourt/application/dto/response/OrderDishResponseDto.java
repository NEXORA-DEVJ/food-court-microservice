package com.pragma.foodcourt.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderDishResponseDto {

    @Schema(description = "Ordered dish", example = "10")
    private Long dishId;

    @Schema(description = "Units ordered", example = "2")
    private Integer quantity;
}
package com.pragma.foodcourt.application.dto.request;

import com.pragma.foodcourt.application.util.RequestValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateOrderRequestDto {

    @Schema(description = "Restaurant the order is placed in", example = "1")
    @NotNull(message = RequestValidationMessages.RESTAURANT_ID_REQUIRED)
    private Long restaurantId;

    @Schema(description = "Dishes of the order, each one with its quantity")
    @NotEmpty(message = RequestValidationMessages.DISHES_REQUIRED)
    private List<@Valid OrderDishRequestDto> dishes;
}
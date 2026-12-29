package com.pragma.foodcourt.application.dto.request;

import com.pragma.foodcourt.application.util.RequestValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderDishRequestDto {

    @Schema(description = "Id of an enabled dish of the selected restaurant", example = "10")
    @NotNull(message = RequestValidationMessages.DISH_ID_REQUIRED)
    private Long dishId;

    @Schema(description = "How many units of the dish (greater than 0)", example = "2")
    @NotNull(message = RequestValidationMessages.QUANTITY_REQUIRED)
    private Integer quantity;
}
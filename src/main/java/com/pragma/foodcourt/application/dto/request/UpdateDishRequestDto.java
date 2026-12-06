package com.pragma.foodcourt.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDishRequestDto {

    @Schema(description = "New dish price (positive integer greater than 0)", example = "32000")
    private Integer price;

    @Schema(description = "New dish description", example = "Doble carne artesanal con queso cheddar")
    private String description;
}
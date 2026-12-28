package com.pragma.foodcourt.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestaurantSummaryResponseDto {

    @Schema(description = "Restaurant name", example = "Hamburgueseria 2015")
    private String name;

    @Schema(description = "Restaurant logo URL", example = "https://public.com/logo.png")
    private String urlLogo;
}
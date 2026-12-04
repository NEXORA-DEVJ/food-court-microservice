package com.pragma.foodcourt.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestaurantResponseDto {

    @Schema(description = "Generated restaurant identifier", example = "1")
    private Long id;

    @Schema(description = "Restaurant name", example = "Hamburgueseria 2015")
    private String name;

    @Schema(description = "Numeric NIT", example = "900123456")
    private String nit;

    @Schema(description = "Restaurant address", example = "Calle 10 # 20-30")
    private String address;

    @Schema(description = "Restaurant phone number", example = "+573105698325")
    private String phone;

    @Schema(description = "Restaurant logo URL", example = "https://public.com/logo.png")
    private String urlLogo;

    @Schema(description = "Owner user identifier", example = "1")
    private Long ownerId;
}
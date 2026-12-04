package com.pragma.foodcourt.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRestaurantRequestDto {

    @Schema(description = "Restaurant name (can include numbers, not only digits)", example = "Hamburgueseria 2015")
    @NotBlank(message = "Restaurant name is required")
    private String name;

    @Schema(description = "Numeric tax identification number (NIT)", example = "900123456")
    @NotBlank(message = "NIT is required")
    private String nit;

    @Schema(description = "Restaurant physical address", example = "Calle 10 # 20-30")
    @NotBlank(message = "Address is required")
    private String address;

    @Schema(description = "Restaurant phone number (max 13 chars, optional '+')", example = "+573105698325")
    @NotBlank(message = "Phone is required")
    private String phone;

    @Schema(description = "URL of the restaurant logo image", example = "https://public.com/logo.png")
    @NotBlank(message = "Logo URL is required")
    private String urlLogo;

    @Schema(description = "ID of the user with OWNER role", example = "1")
    @NotNull(message = "Owner id is required")
    private Long ownerId;
}
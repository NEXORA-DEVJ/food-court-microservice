package com.pragma.foodcourt.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDishRequestDto {

    @Schema(description = "Dish name", example = "Hamburguesa Clasica")
    @NotBlank(message = "Dish name is required")
    private String name;

    @Schema(description = "Dish price (positive integer greater than 0)", example = "25000")
    @NotNull(message = "Dish price is required")
    private Integer price;

    @Schema(description = "Dish description", example = "Carne artesanal de res con queso cheddar y papas")
    @NotBlank(message = "Description is required")
    private String description;

    @Schema(description = "URL of the dish image", example = "https://public.com/burger.png")
    @NotBlank(message = "Image URL is required")
    private String urlImage;

    @Schema(description = "Category identifier", example = "1")
    @NotNull(message = "Category id is required")
    private Long categoryId;

    @Schema(description = "Restaurant identifier", example = "1")
    @NotNull(message = "Restaurant id is required")
    private Long restaurantId;
}
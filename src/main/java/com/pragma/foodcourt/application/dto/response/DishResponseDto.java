package com.pragma.foodcourt.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DishResponseDto {

    @Schema(description = "Generated dish identifier", example = "1")
    private Long id;

    @Schema(description = "Dish name", example = "Hamburguesa Clasica")
    private String name;

    @Schema(description = "Dish price", example = "25000")
    private Integer price;

    @Schema(description = "Dish description", example = "Carne artesanal de res con queso cheddar y papas")
    private String description;

    @Schema(description = "Dish image URL", example = "https://public.com/burger.png")
    private String urlImage;

    @Schema(description = "Whether the dish is active on the menu", example = "true")
    private boolean active;

    @Schema(description = "Category identifier", example = "1")
    private Long categoryId;

    @Schema(description = "Restaurant identifier", example = "1")
    private Long restaurantId;
}
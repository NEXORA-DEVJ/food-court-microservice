package com.pragma.foodcourt.application.dto.request;

import com.pragma.foodcourt.application.util.RequestValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDishRequestDto {

    @Schema(description = "Dish name", example = "Hamburguesa Clasica")
    @NotBlank(message = RequestValidationMessages.DISH_NAME_REQUIRED)
    private String name;

    @Schema(description = "Dish price (positive integer greater than 0)", example = "25000")
    @NotNull(message = RequestValidationMessages.DISH_PRICE_REQUIRED)
    private Integer price;

    @Schema(description = "Dish description", example = "Carne artesanal de res con queso cheddar y papas")
    @NotBlank(message = RequestValidationMessages.DESCRIPTION_REQUIRED)
    private String description;

    @Schema(description = "URL of the dish image", example = "https://public.com/burger.png")
    @NotBlank(message = RequestValidationMessages.IMAGE_URL_REQUIRED)
    private String urlImage;

    @Schema(description = "Category identifier", example = "1")
    @NotNull(message = RequestValidationMessages.CATEGORY_ID_REQUIRED)
    private Long categoryId;

    @Schema(description = "Restaurant identifier", example = "1")
    @NotNull(message = RequestValidationMessages.RESTAURANT_ID_REQUIRED)
    private Long restaurantId;
}
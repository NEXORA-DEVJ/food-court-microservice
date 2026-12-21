package com.pragma.foodcourt.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestaurantEmployeeResponseDto {

    @Schema(description = "Restaurant the employee works for", example = "3")
    private Long restaurantId;

    @Schema(description = "Id of the employee in the users microservice", example = "7")
    private Long employeeId;
}
package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.request.AssignEmployeeRequestDto;
import com.pragma.foodcourt.application.dto.response.RestaurantEmployeeResponseDto;
import com.pragma.foodcourt.application.handler.IRestaurantEmployeeHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.RESTAURANT_EMPLOYEES)
@RequiredArgsConstructor
@Tag(name = "Restaurant employees", description = "Endpoints for linking employees to restaurants")
public class RestaurantEmployeeRestController {

    private final IRestaurantEmployeeHandler restaurantEmployeeHandler;

    @Operation(summary = "Assign an employee to a restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Employee assigned successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid restaurant or employee id"),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not the owner of the restaurant"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found"),
            @ApiResponse(responseCode = "409", description = "Employee is already assigned to a restaurant")
    })
    @PostMapping
    public ResponseEntity<RestaurantEmployeeResponseDto> assignEmployee(
            @PathVariable Long restaurantId,
            @Valid @RequestBody AssignEmployeeRequestDto assignEmployeeRequestDto
    ) {
        RestaurantEmployeeResponseDto assignedEmployee =
                restaurantEmployeeHandler.assignEmployee(restaurantId, assignEmployeeRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(assignedEmployee);
    }
}
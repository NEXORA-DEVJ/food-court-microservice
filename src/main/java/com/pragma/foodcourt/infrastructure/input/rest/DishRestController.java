package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.request.CreateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishStatusRequestDto;
import com.pragma.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.foodcourt.application.handler.IDishHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.DISHES)
@RequiredArgsConstructor
@Tag(name = "Dishes", description = "Endpoints for dish management")
public class DishRestController {

    private final IDishHandler dishHandler;

    @Operation(summary = "Create a new dish for a restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Dish created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid dish data"),
            @ApiResponse(responseCode = "403", description = "User is not the owner of the restaurant"),
            @ApiResponse(responseCode = "404", description = "Restaurant or category not found"),
    })
    @PostMapping
    public ResponseEntity<DishResponseDto> createDish(
            @Valid @RequestBody CreateDishRequestDto createDishRequestDto
    ) {
        DishResponseDto createdDish = dishHandler.createDish(createDishRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDish);
    }

    @Operation(summary = "Update an existing dish price and/or description")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dish updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid dish data or path id"),
            @ApiResponse(responseCode = "403", description = "User is not the owner of the restaurant"),
            @ApiResponse(responseCode = "404", description = "Dish not found")
    })
    @PatchMapping(ApiPaths.ID_SEGMENT)
    public ResponseEntity<DishResponseDto> updateDish(
            @PathVariable Long id,
            @RequestBody UpdateDishRequestDto updateDishRequestDto
    ) {
        return ResponseEntity.ok(dishHandler.updateDish(id, updateDishRequestDto));
    }

    @Operation(summary = "Enable or disable a dish on the menu")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dish status changed successfully"),
            @ApiResponse(responseCode = "400", description = "Missing active status or invalid path id"),
            @ApiResponse(responseCode = "403", description = "User is not the owner of the restaurant"),
            @ApiResponse(responseCode = "404", description = "Dish not found")
    })
    @PatchMapping(ApiPaths.STATUS_SEGMENT)
    public ResponseEntity<DishResponseDto> changeDishStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDishStatusRequestDto updateDishStatusRequestDto
    ) {
        return ResponseEntity.ok(dishHandler.changeDishStatus(id, updateDishStatusRequestDto));
    }
}
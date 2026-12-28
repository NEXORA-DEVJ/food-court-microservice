package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.request.CreateRestaurantRequestDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.foodcourt.application.handler.IRestaurantHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.RESTAURANTS)
@RequiredArgsConstructor
@Tag(name = "Restaurants", description = "Endpoints for restaurant management")
public class RestaurantRestController {

    private final IRestaurantHandler restaurantHandler;

    @Operation(summary = "Create a new restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Restaurant created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid restaurant data or user does not have OWNER role"),
            @ApiResponse(responseCode = "404", description = "Owner user not found"),
            @ApiResponse(responseCode = "409", description = "Restaurant with this NIT already exists"),
            @ApiResponse(responseCode = "503", description = "Users service unavailable")
    })
    @PostMapping
    public ResponseEntity<RestaurantResponseDto> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequestDto createRestaurantRequestDto
    ) {
        RestaurantResponseDto createdRestaurant = restaurantHandler.createRestaurant(createRestaurantRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRestaurant);
    }

    @Operation(summary = "Find a restaurant by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Restaurant found"),
            @ApiResponse(responseCode = "400", description = "Invalid restaurant id"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @GetMapping(ApiPaths.ID_SEGMENT)
    public ResponseEntity<RestaurantResponseDto> findRestaurantById(@PathVariable Long id) {

        return ResponseEntity.ok(restaurantHandler.findRestaurantById(id));
    }

    @Operation(summary = "List restaurants ordered by name, paginated (only name and logo)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page of restaurants, empty content when there are none"),
            @ApiResponse(responseCode = "400", description = "Invalid page number or page size")
    })
    @GetMapping
    public ResponseEntity<PageResponseDto<RestaurantSummaryResponseDto>> findAllRestaurants(
            @RequestParam(name = PaginationParams.PAGE, defaultValue = PaginationParams.DEFAULT_PAGE) Integer page,
            @RequestParam(name = PaginationParams.SIZE, defaultValue = PaginationParams.DEFAULT_SIZE) Integer size
    ) {
        return ResponseEntity.ok(restaurantHandler.findAllRestaurants(page, size));
    }
}
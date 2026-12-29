package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.handler.IDishHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.RESTAURANT_DISHES)
@RequiredArgsConstructor
@Tag(name = "Restaurant menu", description = "Endpoints for browsing the dishes of a restaurant")
public class RestaurantDishRestController {

    private final IDishHandler dishHandler;

    @Operation(summary = "List the active dishes of a restaurant, paginated and optionally filtered by category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page of active dishes, empty content when there are none"),
            @ApiResponse(responseCode = "400", description = "Invalid restaurant id, category id, page number or page size"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found")
    })
    @GetMapping
    public ResponseEntity<PageResponseDto<DishResponseDto>> findDishesByRestaurant(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(name = PaginationParams.PAGE, defaultValue = PaginationParams.DEFAULT_PAGE) Integer page,
            @RequestParam(name = PaginationParams.SIZE, defaultValue = PaginationParams.DEFAULT_SIZE) Integer size
    ) {
        return ResponseEntity.ok(dishHandler.findDishesByRestaurant(restaurantId, categoryId, page, size));
    }
}
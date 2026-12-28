package com.pragma.foodcourt.application.mapper;

import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IRestaurantResponseMapperTest {

    private final IRestaurantResponseMapper restaurantResponseMapper = Mappers.getMapper(IRestaurantResponseMapper.class);

    @Test
    void shouldMapRestaurantPageKeepingOnlyNameAndLogo() {

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Arepas La 70");
        restaurant.setNit("900123456");
        restaurant.setUrlLogo("https://public.com/arepas.png");
        PageResult<Restaurant> restaurantPage = new PageResult<>(List.of(restaurant), 2, 5, 11L, 3);

        PageResponseDto<RestaurantSummaryResponseDto> responsePage =
                restaurantResponseMapper.toSummaryPageResponseDto(restaurantPage);

        RestaurantSummaryResponseDto summary = responsePage.getContent().getFirst();
        assertEquals("Arepas La 70", summary.getName());
        assertEquals("https://public.com/arepas.png", summary.getUrlLogo());
        assertEquals(2, responsePage.getPageNumber());
        assertEquals(5, responsePage.getPageSize());
        assertEquals(11L, responsePage.getTotalElements());
        assertEquals(3, responsePage.getTotalPages());
    }

    @Test
    void shouldMapEmptyPageToEmptyContent() {

        PageResult<Restaurant> emptyPage = new PageResult<>(List.of(), 0, 10, 0L, 0);

        PageResponseDto<RestaurantSummaryResponseDto> responsePage =
                restaurantResponseMapper.toSummaryPageResponseDto(emptyPage);

        assertTrue(responsePage.getContent().isEmpty());
        assertEquals(0L, responsePage.getTotalElements());
    }
}
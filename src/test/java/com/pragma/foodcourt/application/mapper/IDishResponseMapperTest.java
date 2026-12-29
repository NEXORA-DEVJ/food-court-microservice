package com.pragma.foodcourt.application.mapper;

import com.pragma.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.PageResult;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IDishResponseMapperTest {

    private final IDishResponseMapper dishResponseMapper = Mappers.getMapper(IDishResponseMapper.class);

    @Test
    void shouldMapDishPageWithItsPaginationData() {

        Dish dish = new Dish();
        dish.setId(7L);
        dish.setName("Arepa de choclo");
        dish.setPrice(12000);
        dish.setDescription("Arepa dulce con queso");
        dish.setUrlImage("https://public.com/arepa.png");
        dish.setActive(true);
        dish.setCategoryId(3L);
        dish.setRestaurantId(1L);
        PageResult<Dish> dishPage = new PageResult<>(List.of(dish), 1, 5, 6L, 2);

        PageResponseDto<DishResponseDto> responsePage = dishResponseMapper.toPageResponseDto(dishPage);

        DishResponseDto mappedDish = responsePage.getContent().getFirst();
        assertEquals(7L, mappedDish.getId());
        assertEquals("Arepa de choclo", mappedDish.getName());
        assertEquals(12000, mappedDish.getPrice());
        assertEquals(3L, mappedDish.getCategoryId());
        assertTrue(mappedDish.isActive());
        assertEquals(1, responsePage.getPageNumber());
        assertEquals(5, responsePage.getPageSize());
        assertEquals(6L, responsePage.getTotalElements());
        assertEquals(2, responsePage.getTotalPages());
    }

    @Test
    void shouldMapEmptyDishPageToEmptyContent() {

        PageResponseDto<DishResponseDto> responsePage =
                dishResponseMapper.toPageResponseDto(new PageResult<>(List.of(), 0, 10, 0L, 0));

        assertTrue(responsePage.getContent().isEmpty());
        assertEquals(0L, responsePage.getTotalElements());
    }
}
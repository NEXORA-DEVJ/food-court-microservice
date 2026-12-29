package com.pragma.foodcourt.application.handler.impl;

import com.pragma.foodcourt.application.dto.request.CreateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishStatusRequestDto;
import com.pragma.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.mapper.IDishRequestMapper;
import com.pragma.foodcourt.application.mapper.IDishResponseMapper;
import com.pragma.foodcourt.domain.api.IDishServicePort;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishHandlerTest {

    @Mock
    private IDishServicePort dishServicePort;

    @Mock
    private IDishRequestMapper dishRequestMapper;

    @Mock
    private IDishResponseMapper dishResponseMapper;

    @InjectMocks
    private DishHandler dishHandler;

    private CreateDishRequestDto requestDto;
    private Dish mappedDish;
    private Dish createdDish;
    private DishResponseDto expectedResponseDto;

    @BeforeEach
    void setUp() {

        requestDto = new CreateDishRequestDto();
        requestDto.setName("Hamburguesa Clasica");
        requestDto.setPrice(25000);
        requestDto.setDescription("Carne artesanal de res con queso cheddar y papas");
        requestDto.setUrlImage("https://public.com/burger.png");
        requestDto.setCategoryId(1L);
        requestDto.setRestaurantId(1L);

        mappedDish = new Dish();
        mappedDish.setName(requestDto.getName());
        mappedDish.setPrice(requestDto.getPrice());
        mappedDish.setDescription(requestDto.getDescription());
        mappedDish.setUrlImage(requestDto.getUrlImage());
        mappedDish.setCategoryId(requestDto.getCategoryId());
        mappedDish.setRestaurantId(requestDto.getRestaurantId());

        createdDish = new Dish();
        createdDish.setId(1L);
        createdDish.setName(requestDto.getName());
        createdDish.setPrice(requestDto.getPrice());
        createdDish.setDescription(requestDto.getDescription());
        createdDish.setUrlImage(requestDto.getUrlImage());
        createdDish.setActive(true);
        createdDish.setCategoryId(requestDto.getCategoryId());
        createdDish.setRestaurantId(requestDto.getRestaurantId());

        expectedResponseDto = new DishResponseDto();
        expectedResponseDto.setId(1L);
        expectedResponseDto.setName(requestDto.getName());
        expectedResponseDto.setPrice(requestDto.getPrice());
        expectedResponseDto.setDescription(requestDto.getDescription());
        expectedResponseDto.setUrlImage(requestDto.getUrlImage());
        expectedResponseDto.setActive(true);
        expectedResponseDto.setCategoryId(requestDto.getCategoryId());
        expectedResponseDto.setRestaurantId(requestDto.getRestaurantId());
    }

    @Test
    void shouldOrchestrateDishCreationSuccessfully() {

        when(dishRequestMapper.toDish(requestDto)).thenReturn(mappedDish);
        when(dishServicePort.createDish(mappedDish)).thenReturn(createdDish);
        when(dishResponseMapper.toResponseDto(createdDish)).thenReturn(expectedResponseDto);

        DishResponseDto actualResponse = dishHandler.createDish(requestDto);

        assertNotNull(actualResponse);
        assertEquals(1L, actualResponse.getId());
        assertEquals("Hamburguesa Clasica", actualResponse.getName());
        assertEquals(25000, actualResponse.getPrice());
        assertTrue(actualResponse.isActive());
        assertEquals(1L, actualResponse.getCategoryId());
        assertEquals(1L, actualResponse.getRestaurantId());
        verify(dishRequestMapper, times(1)).toDish(requestDto);
        verify(dishServicePort, times(1)).createDish(mappedDish);
        verify(dishResponseMapper, times(1)).toResponseDto(createdDish);
    }

    @Test
    void shouldOrchestrateDishUpdateSuccessfully() {

        UpdateDishRequestDto updateRequestDto = new UpdateDishRequestDto();
        updateRequestDto.setPrice(32000);
        updateRequestDto.setDescription("Doble carne artesanal con queso cheddar");

        Dish updatedDish = new Dish();
        updatedDish.setId(1L);
        updatedDish.setName(createdDish.getName());
        updatedDish.setPrice(32000);
        updatedDish.setDescription("Doble carne artesanal con queso cheddar");
        updatedDish.setUrlImage(createdDish.getUrlImage());
        updatedDish.setActive(true);
        updatedDish.setCategoryId(1L);
        updatedDish.setRestaurantId(1L);

        DishResponseDto updatedResponseDto = new DishResponseDto();
        updatedResponseDto.setId(1L);
        updatedResponseDto.setName(createdDish.getName());
        updatedResponseDto.setPrice(32000);
        updatedResponseDto.setDescription("Doble carne artesanal con queso cheddar");
        updatedResponseDto.setUrlImage(createdDish.getUrlImage());
        updatedResponseDto.setActive(true);
        updatedResponseDto.setCategoryId(1L);
        updatedResponseDto.setRestaurantId(1L);

        when(dishServicePort.updateDish(1L, 32000, "Doble carne artesanal con queso cheddar"))
                .thenReturn(updatedDish);
        when(dishResponseMapper.toResponseDto(updatedDish)).thenReturn(updatedResponseDto);

        DishResponseDto actualResponse = dishHandler.updateDish(1L, updateRequestDto);

        assertNotNull(actualResponse);
        assertEquals(1L, actualResponse.getId());
        assertEquals(32000, actualResponse.getPrice());
        assertEquals("Doble carne artesanal con queso cheddar", actualResponse.getDescription());
        verify(dishServicePort, times(1))
                .updateDish(1L, 32000, "Doble carne artesanal con queso cheddar");
        verify(dishResponseMapper, times(1)).toResponseDto(updatedDish);
    }

    @Test
    void shouldOrchestrateDishStatusChangeSuccessfully() {

        UpdateDishStatusRequestDto statusRequestDto = new UpdateDishStatusRequestDto();
        statusRequestDto.setActive(false);

        Dish disabledDish = new Dish();
        disabledDish.setId(1L);
        disabledDish.setActive(false);

        DishResponseDto disabledResponseDto = new DishResponseDto();
        disabledResponseDto.setId(1L);
        disabledResponseDto.setActive(false);

        when(dishServicePort.changeDishStatus(1L, false)).thenReturn(disabledDish);
        when(dishResponseMapper.toResponseDto(disabledDish)).thenReturn(disabledResponseDto);

        DishResponseDto actualResponse = dishHandler.changeDishStatus(1L, statusRequestDto);

        assertSame(disabledResponseDto, actualResponse);
        assertFalse(actualResponse.isActive());
        verify(dishServicePort, times(1)).changeDishStatus(1L, false);
    }

    @Test
    void shouldOrchestrateRestaurantDishListingSuccessfully() {

        PageResult<Dish> dishPage = new PageResult<>(List.of(createdDish), 0, 10, 1L, 1);
        PageResponseDto<DishResponseDto> expectedPage = new PageResponseDto<>();
        when(dishServicePort.findDishesByRestaurant(1L, 3L, 0, 10)).thenReturn(dishPage);
        when(dishResponseMapper.toPageResponseDto(dishPage)).thenReturn(expectedPage);

        PageResponseDto<DishResponseDto> actualPage = dishHandler.findDishesByRestaurant(1L, 3L, 0, 10);

        assertSame(expectedPage, actualPage);
        verify(dishServicePort, times(1)).findDishesByRestaurant(1L, 3L, 0, 10);
        verify(dishResponseMapper, times(1)).toPageResponseDto(dishPage);
    }
}
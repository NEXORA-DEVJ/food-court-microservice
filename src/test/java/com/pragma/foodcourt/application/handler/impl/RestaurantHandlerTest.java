package com.pragma.foodcourt.application.handler.impl;

import com.pragma.foodcourt.application.dto.request.CreateRestaurantRequestDto;
import com.pragma.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.foodcourt.application.mapper.IRestaurantRequestMapper;
import com.pragma.foodcourt.application.mapper.IRestaurantResponseMapper;
import com.pragma.foodcourt.domain.api.IRestaurantServicePort;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.foodcourt.domain.model.PageResult;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantHandlerTest {

    @Mock
    private IRestaurantServicePort restaurantServicePort;

    @Mock
    private IRestaurantRequestMapper restaurantRequestMapper;

    @Mock
    private IRestaurantResponseMapper restaurantResponseMapper;

    @InjectMocks
    private RestaurantHandler restaurantHandler;

    private CreateRestaurantRequestDto requestDto;
    private Restaurant mappedRestaurant;
    private Restaurant createdRestaurant;
    private RestaurantResponseDto expectedResponseDto;

    @BeforeEach
    void setUp() {

        requestDto = new CreateRestaurantRequestDto();
        requestDto.setName("El Sabor 24");
        requestDto.setNit("900123456");
        requestDto.setAddress("Calle 10 # 20-30");
        requestDto.setPhone("+573005698325");
        requestDto.setUrlLogo("https://example.com/logo.png");
        requestDto.setOwnerId(1L);

        mappedRestaurant = new Restaurant();
        mappedRestaurant.setName(requestDto.getName());
        mappedRestaurant.setNit(requestDto.getNit());
        mappedRestaurant.setAddress(requestDto.getAddress());
        mappedRestaurant.setPhone(requestDto.getPhone());
        mappedRestaurant.setUrlLogo(requestDto.getUrlLogo());
        mappedRestaurant.setOwnerId(requestDto.getOwnerId());

        createdRestaurant = new Restaurant();
        createdRestaurant.setId(1L);
        createdRestaurant.setName(requestDto.getName());
        createdRestaurant.setNit(requestDto.getNit());
        createdRestaurant.setAddress(requestDto.getAddress());
        createdRestaurant.setPhone(requestDto.getPhone());
        createdRestaurant.setUrlLogo(requestDto.getUrlLogo());
        createdRestaurant.setOwnerId(requestDto.getOwnerId());

        expectedResponseDto = new RestaurantResponseDto();
        expectedResponseDto.setId(1L);
        expectedResponseDto.setName("Hamburgueseria 2015");
        expectedResponseDto.setNit("900123456");
        expectedResponseDto.setAddress("Calle 10 # 20-30");
        expectedResponseDto.setPhone("+573105698325");
        expectedResponseDto.setUrlLogo("https://public.com/logo.png");
        expectedResponseDto.setOwnerId(1L);
    }

    @Test
    void shouldOrchestrateRestaurantCreationSuccessfully() {

        when(restaurantRequestMapper.toRestaurant(requestDto)).thenReturn(mappedRestaurant);
        when(restaurantServicePort.createRestaurant(mappedRestaurant)).thenReturn(createdRestaurant);
        when(restaurantResponseMapper.toResponseDto(createdRestaurant)).thenReturn(expectedResponseDto);

        RestaurantResponseDto actualResponse = restaurantHandler.createRestaurant(requestDto);

        assertNotNull(actualResponse);
        assertEquals(1L, actualResponse.getId());
        assertEquals("Hamburgueseria 2015", actualResponse.getName());
        verify(restaurantRequestMapper, times(1)).toRestaurant(requestDto);
        verify(restaurantServicePort, times(1)).createRestaurant(mappedRestaurant);
        verify(restaurantResponseMapper, times(1)).toResponseDto(createdRestaurant);
    }

    @Test
    void shouldOrchestrateRestaurantSearchByIdSuccessfully() {

        when(restaurantServicePort.findRestaurantById(1L)).thenReturn(createdRestaurant);
        when(restaurantResponseMapper.toResponseDto(createdRestaurant)).thenReturn(expectedResponseDto);

        RestaurantResponseDto actualResponse = restaurantHandler.findRestaurantById(1L);

        assertNotNull(actualResponse);
        assertEquals(1L, actualResponse.getId());
        assertEquals(1L, actualResponse.getOwnerId());
        verify(restaurantServicePort, times(1)).findRestaurantById(1L);
        verify(restaurantResponseMapper, times(1)).toResponseDto(createdRestaurant);
    }

    @Test
    void shouldOrchestrateRestaurantListingSuccessfully() {

        PageResult<Restaurant> restaurantPage = new PageResult<>(List.of(createdRestaurant), 0, 10, 1L, 1);
        PageResponseDto<RestaurantSummaryResponseDto> expectedPage = new PageResponseDto<>();
        when(restaurantServicePort.findAllRestaurants(0, 10)).thenReturn(restaurantPage);
        when(restaurantResponseMapper.toSummaryPageResponseDto(restaurantPage)).thenReturn(expectedPage);

        PageResponseDto<RestaurantSummaryResponseDto> actualPage = restaurantHandler.findAllRestaurants(0, 10);

        assertSame(expectedPage, actualPage);
        verify(restaurantServicePort, times(1)).findAllRestaurants(0, 10);
        verify(restaurantResponseMapper, times(1)).toSummaryPageResponseDto(restaurantPage);
    }
}
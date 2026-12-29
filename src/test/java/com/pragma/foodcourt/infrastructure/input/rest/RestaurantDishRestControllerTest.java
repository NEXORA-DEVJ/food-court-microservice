package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.handler.IDishHandler;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.infrastructure.exceptionhandler.ControllerAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RestaurantDishRestControllerTest {

    private static final String RESTAURANT_DISHES_URL = "/api/v1/restaurants/{restaurantId}/dishes";
    private static final Long RESTAURANT_ID = 1L;
    private static final Long CATEGORY_ID = 3L;

    @Mock
    private IDishHandler dishHandler;

    @InjectMocks
    private RestaurantDishRestController restaurantDishRestController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(restaurantDishRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
    }

    @Test
    void shouldReturnOkWithDishPageFilteredByCategory() throws Exception {

        when(dishHandler.findDishesByRestaurant(RESTAURANT_ID, CATEGORY_ID, 1, 5)).thenReturn(buildDishPage());

        mockMvc.perform(get(RESTAURANT_DISHES_URL, RESTAURANT_ID)
                        .param("categoryId", "3")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Arepa de choclo"))
                .andExpect(jsonPath("$.content[0].categoryId").value(CATEGORY_ID))
                .andExpect(jsonPath("$.pageNumber").value(1))
                .andExpect(jsonPath("$.totalElements").value(6));

        verify(dishHandler, times(1)).findDishesByRestaurant(RESTAURANT_ID, CATEGORY_ID, 1, 5);
    }

    @Test
    void shouldListAllCategoriesWithDefaultPaginationWhenNoParametersAreGiven() throws Exception {

        when(dishHandler.findDishesByRestaurant(RESTAURANT_ID, null, 0, 10)).thenReturn(buildDishPage());

        mockMvc.perform(get(RESTAURANT_DISHES_URL, RESTAURANT_ID))
                .andExpect(status().isOk());

        verify(dishHandler, times(1)).findDishesByRestaurant(RESTAURANT_ID, null, 0, 10);
    }

    @Test
    void shouldReturnNotFoundWhenRestaurantDoesNotExist() throws Exception {

        when(dishHandler.findDishesByRestaurant(99L, null, 0, 10))
                .thenThrow(new RestaurantNotFoundException("Restaurant with id 99 was not found"));

        mockMvc.perform(get(RESTAURANT_DISHES_URL, 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Restaurant with id 99 was not found"));
    }

    @Test
    void shouldReturnBadRequestWhenCategoryIdIsNotANumber() throws Exception {

        mockMvc.perform(get(RESTAURANT_DISHES_URL, RESTAURANT_ID).param("categoryId", "drinks"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));

        verifyNoInteractions(dishHandler);
    }

    private PageResponseDto<DishResponseDto> buildDishPage() {

        DishResponseDto dish = new DishResponseDto();
        dish.setId(7L);
        dish.setName("Arepa de choclo");
        dish.setPrice(12000);
        dish.setActive(true);
        dish.setCategoryId(CATEGORY_ID);
        dish.setRestaurantId(RESTAURANT_ID);

        PageResponseDto<DishResponseDto> dishPage = new PageResponseDto<>();
        dishPage.setContent(List.of(dish));
        dishPage.setPageNumber(1);
        dishPage.setPageSize(5);
        dishPage.setTotalElements(6L);
        dishPage.setTotalPages(2);
        return dishPage;
    }
}
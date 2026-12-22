package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.request.CreateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishRequestDto;
import com.pragma.foodcourt.application.dto.request.UpdateDishStatusRequestDto;
import com.pragma.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.foodcourt.application.handler.IDishHandler;
import com.pragma.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.foodcourt.domain.exception.InvalidDishDataException;
import com.pragma.foodcourt.domain.exception.NotRestaurantOwnerException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.infrastructure.exceptionhandler.ControllerAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DishRestControllerTest {

    private static final String CREATE_DISH_URL = "/api/v1/dishes";
    private static final String UPDATE_DISH_URL = "/api/v1/dishes/{id}";
    private static final String DISH_STATUS_URL = "/api/v1/dishes/{id}/status";
    private static final String EMPTY_BODY = "{}";

    @Mock
    private IDishHandler dishHandler;

    @InjectMocks
    private DishRestController dishRestController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private CreateDishRequestDto requestDto;
    private DishResponseDto responseDto;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(dishRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
        objectMapper = new ObjectMapper();

        requestDto = new CreateDishRequestDto();
        requestDto.setName("Hamburguesa Clasica");
        requestDto.setPrice(25000);
        requestDto.setDescription("Carne artesanal de res con queso cheddar y papas");
        requestDto.setUrlImage("https://public.com/burger.png");
        requestDto.setCategoryId(1L);
        requestDto.setRestaurantId(1L);

        responseDto = new DishResponseDto();
        responseDto.setId(10L);
        responseDto.setName("Hamburguesa Clasica");
        responseDto.setPrice(25000);
        responseDto.setDescription("Carne artesanal de res con queso cheddar y papas");
        responseDto.setUrlImage("https://public.com/burger.png");
        responseDto.setActive(true);
        responseDto.setCategoryId(1L);
        responseDto.setRestaurantId(1L);
    }

    @Test
    void shouldReturnCreatedWhenDishRequestIsValid() throws Exception {

        when(dishHandler.createDish(any(CreateDishRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post(CREATE_DISH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.name").value("Hamburguesa Clasica"))
                .andExpect(jsonPath("$.price").value(25000))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.categoryId").value(1L))
                .andExpect(jsonPath("$.restaurantId").value(1L));

        verify(dishHandler, times(1)).createDish(any(CreateDishRequestDto.class));
    }

    @Test
    void shouldReturnBadRequestWhenDtoValidationFails() throws Exception {

        requestDto.setName("");
        requestDto.setPrice(null);

        mockMvc.perform(post(CREATE_DISH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));

        verifyNoInteractions(dishHandler);
    }

    @Test
    void shouldReturnBadRequestWhenJsonIsMalformed() throws Exception {

        mockMvc.perform(post(CREATE_DISH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("Malformed JSON request or invalid field format"));

        verifyNoInteractions(dishHandler);
    }

    @Test
    void shouldReturnBadRequestWhenInvalidDishDataExceptionIsThrown() throws Exception {

        when(dishHandler.createDish(any(CreateDishRequestDto.class)))
                .thenThrow(new InvalidDishDataException("Dish price must be an integer greater than 0"));

        mockMvc.perform(post(CREATE_DISH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("Dish price must be an integer greater than 0"));
    }

    @Test
    void shouldReturnNotFoundWhenRestaurantNotFoundExceptionIsThrown() throws Exception {

        when(dishHandler.createDish(any(CreateDishRequestDto.class)))
                .thenThrow(new RestaurantNotFoundException("Restaurant with id 1 was not found"));

        mockMvc.perform(post(CREATE_DISH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("Restaurant with id 1 was not found"));
    }

    @Test
    void shouldReturnNotFoundWhenCategoryNotFoundExceptionIsThrown() throws Exception {

        when(dishHandler.createDish(any(CreateDishRequestDto.class)))
                .thenThrow(new CategoryNotFoundException("Category with id 1 was not found"));

        mockMvc.perform(post(CREATE_DISH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("Category with id 1 was not found"));
    }

    @Test
    void shouldReturnOkWhenDishUpdateRequestIsValid() throws Exception {

        UpdateDishRequestDto updateRequestDto = new UpdateDishRequestDto();
        updateRequestDto.setPrice(32000);
        updateRequestDto.setDescription("Doble carne artesanal con queso cheddar");

        responseDto.setPrice(32000);
        responseDto.setDescription("Doble carne artesanal con queso cheddar");

        when(dishHandler.updateDish(eq(10L), any(UpdateDishRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(patch(UPDATE_DISH_URL, 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.price").value(32000))
                .andExpect(jsonPath("$.description").value("Doble carne artesanal con queso cheddar"))
                .andExpect(jsonPath("$.name").value("Hamburguesa Clasica"));

        verify(dishHandler, times(1)).updateDish(eq(10L), any(UpdateDishRequestDto.class));
    }

    @Test
    void shouldReturnBadRequestWhenPathIdIsInvalidTypeOnUpdate() throws Exception {

        UpdateDishRequestDto updateRequestDto = new UpdateDishRequestDto();
        updateRequestDto.setPrice(32000);

        mockMvc.perform(patch(UPDATE_DISH_URL, "abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("Invalid path or query parameter format"));

        verifyNoInteractions(dishHandler);
    }

    @Test
    void shouldReturnBadRequestWhenInvalidDishDataExceptionIsThrownOnUpdate() throws Exception {

        UpdateDishRequestDto updateRequestDto = new UpdateDishRequestDto();
        updateRequestDto.setPrice(0);

        when(dishHandler.updateDish(eq(10L), any(UpdateDishRequestDto.class)))
                .thenThrow(new InvalidDishDataException("Dish price must be an integer greater than 0"));

        mockMvc.perform(patch(UPDATE_DISH_URL, 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("Dish price must be an integer greater than 0"));
    }

    @Test
    void shouldReturnNotFoundWhenDishNotFoundExceptionIsThrownOnUpdate() throws Exception {

        UpdateDishRequestDto updateRequestDto = new UpdateDishRequestDto();
        updateRequestDto.setPrice(32000);

        when(dishHandler.updateDish(eq(99L), any(UpdateDishRequestDto.class)))
                .thenThrow(new DishNotFoundException("Dish with id 99 was not found"));

        mockMvc.perform(patch(UPDATE_DISH_URL, 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequestDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("Dish with id 99 was not found"));
    }

    @Test
    void shouldReturnForbiddenWhenUserDoesNotOwnTheRestaurant() throws Exception {

        when(dishHandler.createDish(any(CreateDishRequestDto.class)))
                .thenThrow(new NotRestaurantOwnerException(DomainMessages.NOT_RESTAURANT_OWNER));

        mockMvc.perform(post(CREATE_DISH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(DomainMessages.NOT_RESTAURANT_OWNER));
    }

    @Test
    void shouldReturnOkWhenDishStatusChangeIsValid() throws Exception {

        UpdateDishStatusRequestDto statusRequestDto = new UpdateDishStatusRequestDto();
        statusRequestDto.setActive(false);
        responseDto.setActive(false);

        when(dishHandler.changeDishStatus(eq(10L), any(UpdateDishStatusRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(patch(DISH_STATUS_URL, 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.active").value(false));

        verify(dishHandler, times(1)).changeDishStatus(eq(10L), any(UpdateDishStatusRequestDto.class));
    }

    @Test
    void shouldReturnBadRequestWhenActiveStatusIsMissing() throws Exception {

        mockMvc.perform(patch(DISH_STATUS_URL, 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("active: Active status is required"));

        verifyNoInteractions(dishHandler);
    }

    @Test
    void shouldReturnNotFoundWhenDishDoesNotExistOnStatusChange() throws Exception {

        UpdateDishStatusRequestDto statusRequestDto = new UpdateDishStatusRequestDto();
        statusRequestDto.setActive(false);

        when(dishHandler.changeDishStatus(eq(99L), any(UpdateDishStatusRequestDto.class)))
                .thenThrow(new DishNotFoundException("Dish with id 99 was not found"));

        mockMvc.perform(patch(DISH_STATUS_URL, 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusRequestDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Dish with id 99 was not found"));
    }

    @Test
    void shouldReturnForbiddenWhenUserDoesNotOwnTheRestaurantOnStatusChange() throws Exception {

        UpdateDishStatusRequestDto statusRequestDto = new UpdateDishStatusRequestDto();
        statusRequestDto.setActive(false);

        when(dishHandler.changeDishStatus(eq(10L), any(UpdateDishStatusRequestDto.class)))
                .thenThrow(new NotRestaurantOwnerException(DomainMessages.NOT_RESTAURANT_OWNER));

        mockMvc.perform(patch(DISH_STATUS_URL, 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusRequestDto)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(DomainMessages.NOT_RESTAURANT_OWNER));
    }
}
package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.request.CreateRestaurantRequestDto;
import com.pragma.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.foodcourt.application.handler.IRestaurantHandler;
import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.exception.InvalidRestaurantDataException;
import com.pragma.foodcourt.domain.exception.OwnerNotFoundException;
import com.pragma.foodcourt.domain.exception.RestaurantAlreadyExistsException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.exception.UserNotOwnerException;
import com.pragma.foodcourt.infrastructure.exceptionhandler.ControllerAdvisor;
import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.foodcourt.domain.exception.InvalidPaginationException;
import java.util.List;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RestaurantRestControllerTest {

    private static final String CREATE_RESTAURANT_URL = "/api/v1/restaurants";
    private static final String FIND_RESTAURANT_URL = "/api/v1/restaurants/{id}";
    private static final String LIST_RESTAURANTS_URL = "/api/v1/restaurants";

    @Mock
    private IRestaurantHandler restaurantHandler;

    @InjectMocks
    private RestaurantRestController restaurantRestController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private CreateRestaurantRequestDto requestDto;
    private RestaurantResponseDto responseDto;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(restaurantRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
        objectMapper = new ObjectMapper();

        requestDto = new CreateRestaurantRequestDto();
        requestDto.setName("Hamburgueseria 2015");
        requestDto.setNit("900123456");
        requestDto.setAddress("Calle 10 # 20-30");
        requestDto.setPhone("+573105698325");
        requestDto.setUrlLogo("https://public.com/logo.png");
        requestDto.setOwnerId(1L);

        responseDto = new RestaurantResponseDto();
        responseDto.setId(1L);
        responseDto.setName("Hamburgueseria 2015");
        responseDto.setNit("900123456");
        responseDto.setAddress("Calle 10 # 20-30");
        responseDto.setPhone("+573105698325");
        responseDto.setUrlLogo("https://public.com/logo.png");
        responseDto.setOwnerId(1L);
    }

    @Test
    void shouldReturnCreatedWhenRequestIsValid() throws Exception {

        when(restaurantHandler.createRestaurant(any(CreateRestaurantRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post(CREATE_RESTAURANT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Hamburgueseria 2015"))
                .andExpect(jsonPath("$.nit").value("900123456"))
                .andExpect(jsonPath("$.ownerId").value(1L));

        verify(restaurantHandler, times(1)).createRestaurant(any(CreateRestaurantRequestDto.class));
    }

    @Test
    void shouldReturnBadRequestWhenDtoValidationFails() throws Exception {

        requestDto.setName("");
        requestDto.setOwnerId(null);

        mockMvc.perform(post(CREATE_RESTAURANT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));

        verifyNoInteractions(restaurantHandler);
    }

    @Test
    void shouldReturnBadRequestWhenJsonIsMalformed() throws Exception {

        mockMvc.perform(post(CREATE_RESTAURANT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("Malformed JSON request or invalid field format"));

        verifyNoInteractions(restaurantHandler);
    }

    @Test
    void shouldReturnBadRequestWhenInvalidRestaurantDataExceptionIsThrown() throws Exception {

        when(restaurantHandler.createRestaurant(any(CreateRestaurantRequestDto.class)))
                .thenThrow(new InvalidRestaurantDataException("Restaurant name cannot contain only digits"));

        mockMvc.perform(post(CREATE_RESTAURANT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("Restaurant name cannot contain only digits"));
    }

    @Test
    void shouldReturnBadRequestWhenUserNotOwnerExceptionIsThrown() throws Exception {

        when(restaurantHandler.createRestaurant(any(CreateRestaurantRequestDto.class)))
                .thenThrow(new UserNotOwnerException("User with id 1 does not have OWNER role"));

        mockMvc.perform(post(CREATE_RESTAURANT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("User with id 1 does not have OWNER role"));
    }

    @Test
    void shouldReturnNotFoundWhenOwnerNotFoundExceptionIsThrown() throws Exception {

        when(restaurantHandler.createRestaurant(any(CreateRestaurantRequestDto.class)))
                .thenThrow(new OwnerNotFoundException("Owner user with id 1 was not found"));

        mockMvc.perform(post(CREATE_RESTAURANT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("Owner user with id 1 was not found"));
    }

    @Test
    void shouldReturnConflictWhenRestaurantAlreadyExistsExceptionIsThrown() throws Exception {

        when(restaurantHandler.createRestaurant(any(CreateRestaurantRequestDto.class)))
                .thenThrow(new RestaurantAlreadyExistsException("A restaurant with this NIT already exists"));

        mockMvc.perform(post(CREATE_RESTAURANT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409))
                .andExpect(jsonPath("$.message").value("A restaurant with this NIT already exists"));
    }

    @Test
    void shouldReturnServiceUnavailableWhenExternalServiceExceptionIsThrown() throws Exception {

        when(restaurantHandler.createRestaurant(any(CreateRestaurantRequestDto.class)))
                .thenThrow(new ExternalServiceException("Error communicating with users service"));

        mockMvc.perform(post(CREATE_RESTAURANT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.statusCode").value(503))
                .andExpect(jsonPath("$.message").value("Error communicating with users service"));
    }

    @Test
    void shouldReturnOkWhenRestaurantExists() throws Exception {

        when(restaurantHandler.findRestaurantById(1L)).thenReturn(responseDto);

        mockMvc.perform(get(FIND_RESTAURANT_URL, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.ownerId").value(1L));

        verify(restaurantHandler, times(1)).findRestaurantById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenRestaurantDoesNotExist() throws Exception {

        when(restaurantHandler.findRestaurantById(99L))
                .thenThrow(new RestaurantNotFoundException("Restaurant with id 99 was not found"));

        mockMvc.perform(get(FIND_RESTAURANT_URL, 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("Restaurant with id 99 was not found"));
    }

    @Test
    void shouldReturnBadRequestWhenRestaurantIdIsNotANumber() throws Exception {

        mockMvc.perform(get(FIND_RESTAURANT_URL, "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));

        verifyNoInteractions(restaurantHandler);
    }

    @Test
    void shouldReturnOkWithRestaurantPageWhenListingRestaurants() throws Exception {

        when(restaurantHandler.findAllRestaurants(1, 5)).thenReturn(buildSummaryPage());

        mockMvc.perform(get(LIST_RESTAURANTS_URL).param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Arepas La 70"))
                .andExpect(jsonPath("$.content[0].urlLogo").value("https://public.com/arepas.png"))
                .andExpect(jsonPath("$.content[0].nit").doesNotExist())
                .andExpect(jsonPath("$.pageNumber").value(1))
                .andExpect(jsonPath("$.totalElements").value(6));

        verify(restaurantHandler, times(1)).findAllRestaurants(1, 5);
    }

    @Test
    void shouldUseDefaultPaginationWhenParametersAreMissing() throws Exception {

        when(restaurantHandler.findAllRestaurants(0, 10)).thenReturn(buildSummaryPage());

        mockMvc.perform(get(LIST_RESTAURANTS_URL))
                .andExpect(status().isOk());

        verify(restaurantHandler, times(1)).findAllRestaurants(0, 10);
    }

    @Test
    void shouldReturnBadRequestWhenPaginationIsInvalid() throws Exception {

        when(restaurantHandler.findAllRestaurants(-1, 10))
                .thenThrow(new InvalidPaginationException("Page number must be greater than or equal to 0"));

        mockMvc.perform(get(LIST_RESTAURANTS_URL).param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Page number must be greater than or equal to 0"));
    }

    @Test
    void shouldReturnBadRequestWhenPageIsNotANumber() throws Exception {

        mockMvc.perform(get(LIST_RESTAURANTS_URL).param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));

        verifyNoInteractions(restaurantHandler);
    }

    private PageResponseDto<RestaurantSummaryResponseDto> buildSummaryPage() {

        RestaurantSummaryResponseDto summary = new RestaurantSummaryResponseDto();
        summary.setName("Arepas La 70");
        summary.setUrlLogo("https://public.com/arepas.png");

        PageResponseDto<RestaurantSummaryResponseDto> summaryPage = new PageResponseDto<>();
        summaryPage.setContent(List.of(summary));
        summaryPage.setPageNumber(1);
        summaryPage.setPageSize(5);
        summaryPage.setTotalElements(6L);
        summaryPage.setTotalPages(2);
        return summaryPage;
    }
}
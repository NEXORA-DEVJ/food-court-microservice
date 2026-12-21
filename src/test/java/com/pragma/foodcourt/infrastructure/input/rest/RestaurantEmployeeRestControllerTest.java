package com.pragma.foodcourt.infrastructure.input.rest;

import com.pragma.foodcourt.application.dto.request.AssignEmployeeRequestDto;
import com.pragma.foodcourt.application.dto.response.RestaurantEmployeeResponseDto;
import com.pragma.foodcourt.application.handler.IRestaurantEmployeeHandler;
import com.pragma.foodcourt.domain.exception.EmployeeAlreadyAssignedException;
import com.pragma.foodcourt.domain.exception.NotRestaurantOwnerException;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RestaurantEmployeeRestControllerTest {

    private static final String ASSIGN_EMPLOYEE_URL = "/api/v1/restaurants/{restaurantId}/employees";
    private static final Long RESTAURANT_ID = 3L;
    private static final Long EMPLOYEE_ID = 7L;

    @Mock
    private IRestaurantEmployeeHandler restaurantEmployeeHandler;

    @InjectMocks
    private RestaurantEmployeeRestController restaurantEmployeeRestController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private AssignEmployeeRequestDto requestDto;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(restaurantEmployeeRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
        objectMapper = new ObjectMapper();

        requestDto = new AssignEmployeeRequestDto();
        requestDto.setEmployeeId(EMPLOYEE_ID);
    }

    @Test
    void shouldReturnCreatedWhenEmployeeIsAssigned() throws Exception {

        RestaurantEmployeeResponseDto responseDto = new RestaurantEmployeeResponseDto();
        responseDto.setRestaurantId(RESTAURANT_ID);
        responseDto.setEmployeeId(EMPLOYEE_ID);
        when(restaurantEmployeeHandler.assignEmployee(eq(RESTAURANT_ID), any(AssignEmployeeRequestDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(post(ASSIGN_EMPLOYEE_URL, RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.restaurantId").value(RESTAURANT_ID))
                .andExpect(jsonPath("$.employeeId").value(EMPLOYEE_ID));
    }

    @Test
    void shouldReturnBadRequestWhenEmployeeIdIsMissing() throws Exception {

        requestDto.setEmployeeId(null);

        mockMvc.perform(post(ASSIGN_EMPLOYEE_URL, RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("employeeId: Employee id is required"));

        verifyNoInteractions(restaurantEmployeeHandler);
    }

    @Test
    void shouldReturnForbiddenWhenUserIsNotTheOwner() throws Exception {

        when(restaurantEmployeeHandler.assignEmployee(eq(RESTAURANT_ID), any(AssignEmployeeRequestDto.class)))
                .thenThrow(new NotRestaurantOwnerException("Only the owner of the restaurant can assign its employees"));

        mockMvc.perform(post(ASSIGN_EMPLOYEE_URL, RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Only the owner of the restaurant can assign its employees"));
    }

    @Test
    void shouldReturnConflictWhenEmployeeIsAlreadyAssigned() throws Exception {

        when(restaurantEmployeeHandler.assignEmployee(eq(RESTAURANT_ID), any(AssignEmployeeRequestDto.class)))
                .thenThrow(new EmployeeAlreadyAssignedException("Employee is already assigned to a restaurant"));

        mockMvc.perform(post(ASSIGN_EMPLOYEE_URL, RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Employee is already assigned to a restaurant"));
    }
}
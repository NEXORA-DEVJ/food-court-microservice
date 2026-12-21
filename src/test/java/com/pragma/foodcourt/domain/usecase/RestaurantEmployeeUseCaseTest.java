package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.exception.EmployeeAlreadyAssignedException;
import com.pragma.foodcourt.domain.exception.InvalidRestaurantEmployeeDataException;
import com.pragma.foodcourt.domain.exception.NotRestaurantOwnerException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.model.RestaurantEmployee;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantEmployeeUseCaseTest {

    private static final Long RESTAURANT_ID = 3L;
    private static final Long EMPLOYEE_ID = 7L;
    private static final Long OWNER_ID = 5L;
    private static final Long OTHER_USER_ID = 6L;

    @Mock
    private IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    @InjectMocks
    private RestaurantEmployeeUseCase restaurantEmployeeUseCase;

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {

        restaurant = new Restaurant();
        restaurant.setId(RESTAURANT_ID);
        restaurant.setOwnerId(OWNER_ID);
    }

    @Test
    void shouldAssignEmployeeWhenOwnerOwnsTheRestaurant() {

        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OWNER_ID);
        when(restaurantEmployeePersistencePort.existsByEmployeeId(EMPLOYEE_ID)).thenReturn(false);
        when(restaurantEmployeePersistencePort.saveRestaurantEmployee(any(RestaurantEmployee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RestaurantEmployee assignedEmployee = restaurantEmployeeUseCase.assignEmployee(RESTAURANT_ID, EMPLOYEE_ID);

        ArgumentCaptor<RestaurantEmployee> captor = ArgumentCaptor.forClass(RestaurantEmployee.class);
        verify(restaurantEmployeePersistencePort, times(1)).saveRestaurantEmployee(captor.capture());
        assertEquals(RESTAURANT_ID, captor.getValue().getRestaurantId());
        assertEquals(EMPLOYEE_ID, captor.getValue().getEmployeeId());
        assertEquals(RESTAURANT_ID, assignedEmployee.getRestaurantId());
        assertEquals(EMPLOYEE_ID, assignedEmployee.getEmployeeId());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldThrowInvalidRestaurantEmployeeDataExceptionWhenRestaurantIdIsNotPositive(Long invalidRestaurantId) {

        InvalidRestaurantEmployeeDataException exception = assertThrows(
                InvalidRestaurantEmployeeDataException.class,
                () -> restaurantEmployeeUseCase.assignEmployee(invalidRestaurantId, EMPLOYEE_ID)
        );

        assertEquals("Restaurant id must be a positive number", exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort, restaurantEmployeePersistencePort, authenticatedUserPort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldThrowInvalidRestaurantEmployeeDataExceptionWhenEmployeeIdIsNotPositive(Long invalidEmployeeId) {

        InvalidRestaurantEmployeeDataException exception = assertThrows(
                InvalidRestaurantEmployeeDataException.class,
                () -> restaurantEmployeeUseCase.assignEmployee(RESTAURANT_ID, invalidEmployeeId)
        );

        assertEquals("Employee id must be a positive number", exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort, restaurantEmployeePersistencePort, authenticatedUserPort);
    }

    @Test
    void shouldThrowRestaurantNotFoundExceptionWhenRestaurantDoesNotExist() {

        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        RestaurantNotFoundException exception = assertThrows(
                RestaurantNotFoundException.class,
                () -> restaurantEmployeeUseCase.assignEmployee(RESTAURANT_ID, EMPLOYEE_ID)
        );

        assertEquals("Restaurant with id 3 was not found", exception.getMessage());
        verifyNoInteractions(restaurantEmployeePersistencePort, authenticatedUserPort);
    }

    @Test
    void shouldThrowNotRestaurantOwnerExceptionWhenUserDoesNotOwnTheRestaurant() {

        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OTHER_USER_ID);

        NotRestaurantOwnerException exception = assertThrows(
                NotRestaurantOwnerException.class,
                () -> restaurantEmployeeUseCase.assignEmployee(RESTAURANT_ID, EMPLOYEE_ID)
        );

        assertEquals("Only the owner of the restaurant can assign its employees", exception.getMessage());
        verifyNoInteractions(restaurantEmployeePersistencePort);
    }

    @Test
    void shouldThrowEmployeeAlreadyAssignedExceptionWhenEmployeeAlreadyWorksForARestaurant() {

        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OWNER_ID);
        when(restaurantEmployeePersistencePort.existsByEmployeeId(EMPLOYEE_ID)).thenReturn(true);

        EmployeeAlreadyAssignedException exception = assertThrows(
                EmployeeAlreadyAssignedException.class,
                () -> restaurantEmployeeUseCase.assignEmployee(RESTAURANT_ID, EMPLOYEE_ID)
        );

        assertEquals("Employee is already assigned to a restaurant", exception.getMessage());
        verify(restaurantEmployeePersistencePort, never()).saveRestaurantEmployee(any(RestaurantEmployee.class));
    }
}
package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.RestaurantEmployee;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEmployeeEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.IRestaurantEmployeeEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantEmployeeRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantEmployeeJpaAdapterTest {

    private static final Long RESTAURANT_ID = 3L;
    private static final Long EMPLOYEE_ID = 7L;

    @Mock
    private IRestaurantEmployeeRepository restaurantEmployeeRepository;

    @Mock
    private IRestaurantRepository restaurantRepository;

    @Mock
    private IRestaurantEmployeeEntityMapper restaurantEmployeeEntityMapper;

    @InjectMocks
    private RestaurantEmployeeJpaAdapter restaurantEmployeeJpaAdapter;

    private RestaurantEmployee restaurantEmployee;

    @BeforeEach
    void setUp() {

        restaurantEmployee = new RestaurantEmployee(RESTAURANT_ID, EMPLOYEE_ID);
    }

    @Test
    void shouldSaveRestaurantEmployeeLinkedToItsRestaurantEntity() {

        RestaurantEntity restaurantEntity = new RestaurantEntity();
        restaurantEntity.setId(RESTAURANT_ID);
        RestaurantEmployeeEntity mappedEntity = new RestaurantEmployeeEntity();
        RestaurantEmployeeEntity savedEntity = new RestaurantEmployeeEntity();
        RestaurantEmployee expectedEmployee = new RestaurantEmployee(RESTAURANT_ID, EMPLOYEE_ID);
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurantEntity));
        when(restaurantEmployeeEntityMapper.toEntity(restaurantEmployee)).thenReturn(mappedEntity);
        when(restaurantEmployeeRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(restaurantEmployeeEntityMapper.toRestaurantEmployee(savedEntity)).thenReturn(expectedEmployee);

        RestaurantEmployee result = restaurantEmployeeJpaAdapter.saveRestaurantEmployee(restaurantEmployee);

        assertSame(restaurantEntity, mappedEntity.getRestaurant());
        assertSame(expectedEmployee, result);
    }

    @Test
    void shouldThrowRestaurantNotFoundExceptionWhenRestaurantEntityDoesNotExist() {

        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        RestaurantNotFoundException exception = assertThrows(
                RestaurantNotFoundException.class,
                () -> restaurantEmployeeJpaAdapter.saveRestaurantEmployee(restaurantEmployee)
        );

        assertEquals("Restaurant with id 3 was not found", exception.getMessage());
        verify(restaurantEmployeeRepository, never()).save(any(RestaurantEmployeeEntity.class));
    }

    @Test
    void shouldReturnTrueWhenEmployeeIsAlreadyAssigned() {

        when(restaurantEmployeeRepository.existsByEmployeeId(EMPLOYEE_ID)).thenReturn(true);

        assertTrue(restaurantEmployeeJpaAdapter.existsByEmployeeId(EMPLOYEE_ID));
    }

    @Test
    void shouldFindTheRestaurantLinkOfAnEmployee() {

        RestaurantEmployeeEntity foundEntity = new RestaurantEmployeeEntity();
        RestaurantEmployee expectedEmployee = new RestaurantEmployee(RESTAURANT_ID, EMPLOYEE_ID);
        when(restaurantEmployeeRepository.findByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.of(foundEntity));
        when(restaurantEmployeeEntityMapper.toRestaurantEmployee(foundEntity)).thenReturn(expectedEmployee);

        Optional<RestaurantEmployee> result = restaurantEmployeeJpaAdapter.findByEmployeeId(EMPLOYEE_ID);

        assertSame(expectedEmployee, result.orElseThrow());
    }

    @Test
    void shouldReturnEmptyWhenEmployeeHasNoRestaurant() {

        when(restaurantEmployeeRepository.findByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.empty());

        assertTrue(restaurantEmployeeJpaAdapter.findByEmployeeId(EMPLOYEE_ID).isEmpty());
    }
}
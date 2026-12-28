package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.IRestaurantEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.pragma.foodcourt.domain.model.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.util.List;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantJpaAdapterTest {

    @Mock
    private IRestaurantRepository restaurantRepository;

    @Mock
    private IRestaurantEntityMapper restaurantEntityMapper;

    @InjectMocks
    private RestaurantJpaAdapter restaurantJpaAdapter;

    private Restaurant inputRestaurant;
    private RestaurantEntity mappedEntity;
    private RestaurantEntity savedEntity;
    private Restaurant expectedRestaurant;

    @BeforeEach
    void setUp() {

        inputRestaurant = new Restaurant();
        inputRestaurant.setName("Hamburgueseria 2015");
        inputRestaurant.setNit("900123456");
        inputRestaurant.setAddress("Calle 10 # 20-30");
        inputRestaurant.setPhone("+573105698325");
        inputRestaurant.setUrlLogo("https://public.com/logo.png");
        inputRestaurant.setOwnerId(1L);

        mappedEntity = new RestaurantEntity();
        mappedEntity.setName("Hamburgueseria 2015");
        mappedEntity.setNit("900123456");
        mappedEntity.setAddress("Calle 10 # 20-30");
        mappedEntity.setPhone("+573105698325");
        mappedEntity.setUrlLogo("https://public.com/logo.png");
        mappedEntity.setOwnerId(1L);

        savedEntity = new RestaurantEntity(
                1L,
                "Hamburgueseria 2015",
                "900123456",
                "Calle 10 # 20-30",
                "+573105698325",
                "https://public.com/logo.png",
                1L
        );

        expectedRestaurant = new Restaurant();
        expectedRestaurant.setId(1L);
        expectedRestaurant.setName("Hamburgueseria 2015");
        expectedRestaurant.setNit("900123456");
        expectedRestaurant.setAddress("Calle 10 # 20-30");
        expectedRestaurant.setPhone("+573105698325");
        expectedRestaurant.setUrlLogo("https://public.com/logo.png");
        expectedRestaurant.setOwnerId(1L);
    }

    @Test
    void shouldSaveRestaurantSuccessfully() {

        when(restaurantEntityMapper.toEntity(inputRestaurant)).thenReturn(mappedEntity);
        when(restaurantRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(restaurantEntityMapper.toRestaurant(savedEntity)).thenReturn(expectedRestaurant);

        Restaurant actualRestaurant = restaurantJpaAdapter.saveRestaurant(inputRestaurant);

        assertNotNull(actualRestaurant);
        assertEquals(1L, actualRestaurant.getId());
        assertEquals("900123456", actualRestaurant.getNit());
        verify(restaurantEntityMapper, times(1)).toEntity(inputRestaurant);
        verify(restaurantRepository, times(1)).save(mappedEntity);
        verify(restaurantEntityMapper, times(1)).toRestaurant(savedEntity);
    }

    @Test
    void shouldReturnTrueWhenNitExists() {

        String nit = "900123456";
        when(restaurantRepository.existsByNit(nit)).thenReturn(true);

        boolean exists = restaurantJpaAdapter.existsByNit(nit);

        assertTrue(exists);
        verify(restaurantRepository, times(1)).existsByNit(nit);
    }

    @Test
    void shouldReturnFalseWhenNitDoesNotExist() {

        String nit = "999999999";
        when(restaurantRepository.existsByNit(nit)).thenReturn(false);

        boolean exists = restaurantJpaAdapter.existsByNit(nit);

        assertFalse(exists);
        verify(restaurantRepository, times(1)).existsByNit(nit);
    }

    @Test
    void shouldReturnRestaurantWhenFoundById() {

        Long restaurantId = 1L;
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(savedEntity));
        when(restaurantEntityMapper.toRestaurant(savedEntity)).thenReturn(expectedRestaurant);

        Optional<Restaurant> result = restaurantJpaAdapter.findById(restaurantId);

        assertTrue(result.isPresent());
        assertEquals(restaurantId, result.get().getId());
        verify(restaurantRepository, times(1)).findById(restaurantId);
        verify(restaurantEntityMapper, times(1)).toRestaurant(savedEntity);
    }

    @Test
    void shouldReturnEmptyOptionalWhenRestaurantNotFoundById() {

        Long restaurantId = 99L;
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.empty());

        Optional<Restaurant> result = restaurantJpaAdapter.findById(restaurantId);

        assertTrue(result.isEmpty());
        verify(restaurantRepository, times(1)).findById(restaurantId);
    }

    @Test
    void shouldRequestRequestedPageOrderedByNameAndMapItToDomain() {

        PageRequest expectedPageRequest = PageRequest.of(1, 2);
        Page<RestaurantEntity> entityPage = new PageImpl<>(List.of(savedEntity), expectedPageRequest, 3L);
        when(restaurantRepository.findAllByOrderByNameAsc(expectedPageRequest)).thenReturn(entityPage);
        when(restaurantEntityMapper.toRestaurant(savedEntity)).thenReturn(expectedRestaurant);

        PageResult<Restaurant> result = restaurantJpaAdapter.findAllOrderedByName(1, 2);

        assertEquals(List.of(expectedRestaurant), result.getContent());
        assertEquals(1, result.getPageNumber());
        assertEquals(2, result.getPageSize());
        assertEquals(3L, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
        verify(restaurantRepository, times(1)).findAllByOrderByNameAsc(expectedPageRequest);
    }

    @Test
    void shouldReturnEmptyPageWhenRepositoryHasNoRestaurants() {

        PageRequest expectedPageRequest = PageRequest.of(0, 10);
        when(restaurantRepository.findAllByOrderByNameAsc(expectedPageRequest))
                .thenReturn(new PageImpl<>(List.of(), expectedPageRequest, 0L));

        PageResult<Restaurant> result = restaurantJpaAdapter.findAllOrderedByName(0, 10);

        assertTrue(result.getContent().isEmpty());
        assertEquals(0L, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
    }
}
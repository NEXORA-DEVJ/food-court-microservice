package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.CategoryEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.DishEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.IDishEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.ICategoryRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IDishRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishJpaAdapterTest {

    @Mock
    private IDishRepository dishRepository;

    @Mock
    private ICategoryRepository categoryRepository;

    @Mock
    private IRestaurantRepository restaurantRepository;

    @Mock
    private IDishEntityMapper dishEntityMapper;

    @InjectMocks
    private DishJpaAdapter dishJpaAdapter;

    private Dish inputDish;
    private CategoryEntity categoryEntity;
    private RestaurantEntity restaurantEntity;
    private DishEntity mappedEntity;
    private DishEntity savedEntity;
    private Dish expectedDish;

    @BeforeEach
    void setUp() {

        inputDish = new Dish();
        inputDish.setName("Hamburguesa Clasica");
        inputDish.setPrice(25000);
        inputDish.setDescription("Carne artesanal de res con queso cheddar y papas");
        inputDish.setUrlImage("https://public.com/burger.png");
        inputDish.setActive(true);
        inputDish.setCategoryId(1L);
        inputDish.setRestaurantId(1L);

        categoryEntity = new CategoryEntity(1L, "MAIN_COURSE", "Main dishes");
        restaurantEntity = new RestaurantEntity(
                1L,
                "Hamburgueseria 2015",
                "900123456",
                "Calle 10 # 20-30",
                "+573105698325",
                "https://public.com/logo.png",
                1L
        );

        mappedEntity = new DishEntity();
        mappedEntity.setName(inputDish.getName());
        mappedEntity.setPrice(inputDish.getPrice());
        mappedEntity.setDescription(inputDish.getDescription());
        mappedEntity.setUrlImage(inputDish.getUrlImage());
        mappedEntity.setActive(true);

        savedEntity = new DishEntity(
                10L,
                inputDish.getName(),
                inputDish.getPrice(),
                inputDish.getDescription(),
                inputDish.getUrlImage(),
                true,
                categoryEntity,
                restaurantEntity
        );

        expectedDish = new Dish();
        expectedDish.setId(10L);
        expectedDish.setName(inputDish.getName());
        expectedDish.setPrice(inputDish.getPrice());
        expectedDish.setDescription(inputDish.getDescription());
        expectedDish.setUrlImage(inputDish.getUrlImage());
        expectedDish.setActive(true);
        expectedDish.setCategoryId(1L);
        expectedDish.setRestaurantId(1L);
    }

    @Test
    void shouldSaveDishSuccessfully() {

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoryEntity));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurantEntity));
        when(dishEntityMapper.toEntity(inputDish)).thenReturn(mappedEntity);
        when(dishRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(dishEntityMapper.toDish(savedEntity)).thenReturn(expectedDish);

        Dish actualDish = dishJpaAdapter.saveDish(inputDish);

        assertNotNull(actualDish);
        assertEquals(10L, actualDish.getId());
        assertEquals(1L, actualDish.getCategoryId());
        assertEquals(1L, actualDish.getRestaurantId());
        assertTrue(actualDish.isActive());
        assertEquals(categoryEntity, mappedEntity.getCategory());
        assertEquals(restaurantEntity, mappedEntity.getRestaurant());
        verify(dishRepository, times(1)).save(mappedEntity);
    }

    @Test
    void shouldThrowCategoryNotFoundExceptionWhenCategoryDoesNotExist() {

        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> dishJpaAdapter.saveDish(inputDish));
        verifyNoInteractions(restaurantRepository, dishEntityMapper, dishRepository);
    }

    @Test
    void shouldThrowRestaurantNotFoundExceptionWhenRestaurantDoesNotExist() {

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoryEntity));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RestaurantNotFoundException.class, () -> dishJpaAdapter.saveDish(inputDish));
        verifyNoInteractions(dishEntityMapper, dishRepository);
    }

    @Test
    void shouldReturnDishWhenFoundById() {

        when(dishRepository.findById(10L)).thenReturn(Optional.of(savedEntity));
        when(dishEntityMapper.toDish(savedEntity)).thenReturn(expectedDish);

        Optional<Dish> result = dishJpaAdapter.findById(10L);

        assertTrue(result.isPresent());
        assertEquals(10L, result.get().getId());
        verify(dishRepository, times(1)).findById(10L);
        verify(dishEntityMapper, times(1)).toDish(savedEntity);
    }

    @Test
    void shouldReturnEmptyOptionalWhenDishNotFoundById() {

        when(dishRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Dish> result = dishJpaAdapter.findById(99L);

        assertTrue(result.isEmpty());
        verify(dishRepository, times(1)).findById(99L);
    }

    @Test
    void shouldRequestActiveDishesOfRestaurantOrderedById() {

        PageRequest expectedPageRequest = PageRequest.of(0, 10);
        when(dishRepository.findAllByRestaurantIdAndActiveTrueOrderByIdAsc(1L, expectedPageRequest))
                .thenReturn(new PageImpl<>(List.of(savedEntity), expectedPageRequest, 1L));
        when(dishEntityMapper.toDish(savedEntity)).thenReturn(expectedDish);

        PageResult<Dish> result = dishJpaAdapter.findActiveByRestaurant(1L, 0, 10);

        assertEquals(List.of(expectedDish), result.getContent());
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(1L, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        verifyNoInteractions(categoryRepository, restaurantRepository);
    }

    @Test
    void shouldRequestActiveDishesOfRestaurantFilteredByCategory() {

        PageRequest expectedPageRequest = PageRequest.of(1, 2);
        when(dishRepository.findAllByRestaurantIdAndCategoryIdAndActiveTrueOrderByIdAsc(1L, 3L, expectedPageRequest))
                .thenReturn(new PageImpl<>(List.of(), expectedPageRequest, 2L));

        PageResult<Dish> result = dishJpaAdapter.findActiveByRestaurantAndCategory(1L, 3L, 1, 2);

        assertTrue(result.getContent().isEmpty());
        assertEquals(1, result.getPageNumber());
        assertEquals(2L, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        verify(dishRepository, times(1))
                .findAllByRestaurantIdAndCategoryIdAndActiveTrueOrderByIdAsc(1L, 3L, expectedPageRequest);
    }
}
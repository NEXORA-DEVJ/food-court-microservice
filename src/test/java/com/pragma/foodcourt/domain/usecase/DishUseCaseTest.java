package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.foodcourt.domain.exception.InvalidDishDataException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Category;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishUseCaseTest {

    @Mock
    private IDishPersistencePort dishPersistencePort;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private ICategoryPersistencePort categoryPersistencePort;

    @InjectMocks
    private DishUseCase dishUseCase;

    private Dish validDish;
    private Restaurant existingRestaurant;
    private Category existingCategory;

    @BeforeEach
    void setUp() {

        validDish = new Dish();
        validDish.setName("Hamburguesa Clasica");
        validDish.setPrice(25000);
        validDish.setDescription("Carne artesanal de res con queso cheddar y papas");
        validDish.setUrlImage("https://public.com/burger.png");
        validDish.setCategoryId(1L);
        validDish.setRestaurantId(1L);
        validDish.setActive(false);

        existingRestaurant = new Restaurant();
        existingRestaurant.setId(1L);
        existingRestaurant.setName("Hamburgueseria 2015");

        existingCategory = new Category();
        existingCategory.setId(1L);
        existingCategory.setName("MAIN_COURSE");
    }

    @Test
    void shouldCreateDishSuccessfullyAndForceActiveTrue() {

        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(categoryPersistencePort.findById(1L)).thenReturn(Optional.of(existingCategory));
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> {
            Dish saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        Dish result = dishUseCase.createDish(validDish);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("Hamburguesa Clasica", result.getName());
        assertEquals(25000, result.getPrice());
        assertTrue(result.isActive());
        verify(restaurantPersistencePort, times(1)).findById(1L);
        verify(categoryPersistencePort, times(1)).findById(1L);
        verify(dishPersistencePort, times(1)).saveDish(validDish);
    }

    @Test
    void shouldThrowExceptionWhenDishIsNull() {

        assertThrows(InvalidDishDataException.class, () -> dishUseCase.createDish(null));
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort, dishPersistencePort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void shouldThrowExceptionWhenNameIsInvalid(String invalidName) {

        validDish.setName(invalidName);

        assertThrows(InvalidDishDataException.class, () -> dishUseCase.createDish(validDish));
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort, dishPersistencePort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1, -5000})
    void shouldThrowExceptionWhenPriceIsNotPositive(Integer invalidPrice) {

        validDish.setPrice(invalidPrice);

        assertThrows(InvalidDishDataException.class, () -> dishUseCase.createDish(validDish));
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort, dishPersistencePort);
    }

    @Test
    void shouldCreateDishWhenPriceIsMinimumValidValueOne() {

        validDish.setPrice(1);
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(categoryPersistencePort.findById(1L)).thenReturn(Optional.of(existingCategory));
        when(dishPersistencePort.saveDish(any(Dish.class))).thenReturn(validDish);

        Dish result = dishUseCase.createDish(validDish);

        assertNotNull(result);
        assertEquals(1, result.getPrice());
        assertTrue(result.isActive());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowExceptionWhenDescriptionIsInvalid(String invalidDescription) {

        validDish.setDescription(invalidDescription);

        assertThrows(InvalidDishDataException.class, () -> dishUseCase.createDish(validDish));
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort, dishPersistencePort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowExceptionWhenUrlImageIsInvalid(String invalidUrlImage) {

        validDish.setUrlImage(invalidUrlImage);

        assertThrows(InvalidDishDataException.class, () -> dishUseCase.createDish(validDish));
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort, dishPersistencePort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldThrowExceptionWhenCategoryIdIsInvalid(Long invalidCategoryId) {

        validDish.setCategoryId(invalidCategoryId);

        assertThrows(InvalidDishDataException.class, () -> dishUseCase.createDish(validDish));
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort, dishPersistencePort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -5L})
    void shouldThrowExceptionWhenRestaurantIdIsInvalid(Long invalidRestaurantId) {

        validDish.setRestaurantId(invalidRestaurantId);

        assertThrows(InvalidDishDataException.class, () -> dishUseCase.createDish(validDish));
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort, dishPersistencePort);
    }

    @Test
    void shouldThrowRestaurantNotFoundExceptionWhenRestaurantDoesNotExist() {

        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RestaurantNotFoundException.class, () -> dishUseCase.createDish(validDish));
        verify(restaurantPersistencePort, times(1)).findById(1L);
        verifyNoInteractions(categoryPersistencePort, dishPersistencePort);
    }

    @Test
    void shouldThrowCategoryNotFoundExceptionWhenCategoryDoesNotExist() {

        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(categoryPersistencePort.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> dishUseCase.createDish(validDish));
        verify(restaurantPersistencePort, times(1)).findById(1L);
        verify(categoryPersistencePort, times(1)).findById(1L);
        verifyNoInteractions(dishPersistencePort);
    }
}
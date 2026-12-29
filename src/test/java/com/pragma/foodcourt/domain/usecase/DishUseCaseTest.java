package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.foodcourt.domain.exception.InvalidDishDataException;
import com.pragma.foodcourt.domain.exception.InvalidPaginationException;
import com.pragma.foodcourt.domain.exception.NotRestaurantOwnerException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Category;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import java.util.List;
import java.util.Optional;

import com.pragma.foodcourt.domain.util.DomainConstants;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishUseCaseTest {

    private static final Long OWNER_ID = 5L;
    private static final Long OTHER_USER_ID = 6L;

    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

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
        existingRestaurant.setOwnerId(OWNER_ID);

        existingCategory = new Category();
        existingCategory.setId(1L);
        existingCategory.setName("MAIN_COURSE");
    }

    @Test
    void shouldCreateDishSuccessfullyAndForceActiveTrue() {

        givenRestaurantOwnedByAuthenticatedUser();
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
        givenRestaurantOwnedByAuthenticatedUser();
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

        givenRestaurantOwnedByAuthenticatedUser();
        when(categoryPersistencePort.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> dishUseCase.createDish(validDish));
        verify(restaurantPersistencePort, times(1)).findById(1L);
        verify(categoryPersistencePort, times(1)).findById(1L);
        verifyNoInteractions(dishPersistencePort);
    }

    @Test
    void shouldUpdateDishPriceAndDescriptionSuccessfully() {

        validDish.setId(10L);
        validDish.setActive(true);
        when(dishPersistencePort.findById(10L)).thenReturn(Optional.of(validDish));
        givenRestaurantOwnedByAuthenticatedUser();
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dish result = dishUseCase.updateDish(10L, 32000, "Doble carne artesanal con queso cheddar");

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals(32000, result.getPrice());
        assertEquals("Doble carne artesanal con queso cheddar", result.getDescription());
        assertEquals("Hamburguesa Clasica", result.getName());
        assertEquals("https://public.com/burger.png", result.getUrlImage());
        assertTrue(result.isActive());
        assertEquals(1L, result.getCategoryId());
        assertEquals(1L, result.getRestaurantId());
        verify(dishPersistencePort, times(1)).findById(10L);
        verify(dishPersistencePort, times(1)).saveDish(validDish);
    }

    @Test
    void shouldUpdateOnlyPriceWhenDescriptionIsNull() {

        validDish.setId(10L);
        validDish.setActive(true);
        when(dishPersistencePort.findById(10L)).thenReturn(Optional.of(validDish));
        givenRestaurantOwnedByAuthenticatedUser();
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dish result = dishUseCase.updateDish(10L, 28000, null);

        assertEquals(28000, result.getPrice());
        assertEquals("Carne artesanal de res con queso cheddar y papas", result.getDescription());
        verify(dishPersistencePort, times(1)).saveDish(validDish);
    }

    @Test
    void shouldUpdateOnlyDescriptionWhenPriceIsNull() {

        validDish.setId(10L);
        validDish.setActive(true);
        when(dishPersistencePort.findById(10L)).thenReturn(Optional.of(validDish));
        givenRestaurantOwnedByAuthenticatedUser();
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dish result = dishUseCase.updateDish(10L, null, "Nueva receta especial de la casa");

        assertEquals(25000, result.getPrice());
        assertEquals("Nueva receta especial de la casa", result.getDescription());
        verify(dishPersistencePort, times(1)).saveDish(validDish);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -3L})
    void shouldThrowInvalidDishDataExceptionWhenDishIdIsInvalidOnUpdate(Long invalidDishId) {

        assertThrows(
                InvalidDishDataException.class,
                () -> dishUseCase.updateDish(invalidDishId, 30000, "Nueva descripcion")
        );
        verifyNoInteractions(dishPersistencePort);
    }

    @Test
    void shouldThrowInvalidDishDataExceptionWhenPriceAndDescriptionAreBothNull() {

        assertThrows(InvalidDishDataException.class, () -> dishUseCase.updateDish(10L, null, null));
        verifyNoInteractions(dishPersistencePort);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -2500})
    void shouldThrowInvalidDishDataExceptionWhenUpdatedPriceIsNotPositive(Integer invalidPrice) {

        assertThrows(
                InvalidDishDataException.class,
                () -> dishUseCase.updateDish(10L, invalidPrice, "Nueva descripcion")
        );
        verifyNoInteractions(dishPersistencePort);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t"})
    void shouldThrowInvalidDishDataExceptionWhenUpdatedDescriptionIsBlank(String invalidDescription) {

        assertThrows(
                InvalidDishDataException.class,
                () -> dishUseCase.updateDish(10L, 30000, invalidDescription)
        );
        verifyNoInteractions(dishPersistencePort);
    }

    @Test
    void shouldThrowDishNotFoundExceptionWhenDishDoesNotExistOnUpdate() {

        when(dishPersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                DishNotFoundException.class,
                () -> dishUseCase.updateDish(99L, 30000, "Nueva descripcion")
        );
        verify(dishPersistencePort, times(1)).findById(99L);
        verify(dishPersistencePort, never()).saveDish(any(Dish.class));
    }

    @Test
    void shouldCreateDishWhenNameHasExactlyMaxLength(){

        validDish.setName("a".repeat(DomainConstants.MAX_DISH_NAME_LENGTH));

        givenRestaurantOwnedByAuthenticatedUser();

        when(categoryPersistencePort.findById(1L)).thenReturn(Optional.of(existingCategory));
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dish result = dishUseCase.createDish(validDish);

        assertEquals(DomainConstants.MAX_DISH_NAME_LENGTH, result.getName().length());
    }

    @Test
    void shouldThrowInvalidDishDataExceptionWhenNameExceedsMaxLength() {

        validDish.setName("a".repeat(DomainConstants.MAX_DISH_NAME_LENGTH + 1));

        InvalidDishDataException exception = assertThrows(
                InvalidDishDataException.class,
                () -> dishUseCase.createDish(validDish)
        );

        assertEquals("Dish name must have at most 100 characters", exception.getMessage());
        verifyNoInteractions(dishPersistencePort, restaurantPersistencePort, categoryPersistencePort);
    }

    @Test
    void shouldThrowInvalidDishDataExceptionWhenUpdatedDescriptionExceedsMaxLength() {

        String longDescription = "a".repeat(DomainConstants.MAX_DISH_DESCRIPTION_LENGTH + 1);

        assertThrows(
                InvalidDishDataException.class,
                () -> dishUseCase.updateDish(10L, null, longDescription)
        );
        verifyNoInteractions(dishPersistencePort);
    }

    @Test
    void shouldThrowNotRestaurantOwnerExceptionWhenCreatingDishInAnotherRestaurant() {

        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OTHER_USER_ID);

        assertThrows(NotRestaurantOwnerException.class, () -> dishUseCase.createDish(validDish));
        verifyNoInteractions(categoryPersistencePort, dishPersistencePort);
    }

    @Test
    void shouldThrowNotRestaurantOwnerExceptionWhenUpdatingDishOfAnotherRestaurant() {

        when(dishPersistencePort.findById(10L)).thenReturn(Optional.of(validDish));
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OTHER_USER_ID);

        assertThrows(NotRestaurantOwnerException.class,
                () -> dishUseCase.updateDish(10L, 30000, "Nueva descripcion"));
        verify(dishPersistencePort, never()).saveDish(any(Dish.class));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldChangeDishStatusWhenOwnerOwnsTheRestaurant(boolean newStatus) {

        validDish.setId(10L);
        validDish.setActive(!newStatus);
        when(dishPersistencePort.findById(10L)).thenReturn(Optional.of(validDish));
        givenRestaurantOwnedByAuthenticatedUser();
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dish result = dishUseCase.changeDishStatus(10L, newStatus);

        assertEquals(newStatus, result.isActive());
        assertEquals(25000, result.getPrice());
        assertEquals("Carne artesanal de res con queso cheddar y papas", result.getDescription());
        verify(dishPersistencePort, times(1)).saveDish(validDish);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -3L})
    void shouldThrowInvalidDishDataExceptionWhenDishIdIsInvalidOnStatusChange(Long invalidDishId) {

        InvalidDishDataException exception = assertThrows(
                InvalidDishDataException.class,
                () -> dishUseCase.changeDishStatus(invalidDishId, false)
        );

        assertEquals("Dish id must be a positive number", exception.getMessage());
        verifyNoInteractions(dishPersistencePort);
    }

    @Test
    void shouldThrowInvalidDishDataExceptionWhenActiveStatusIsNull() {

        InvalidDishDataException exception = assertThrows(
                InvalidDishDataException.class,
                () -> dishUseCase.changeDishStatus(10L, null)
        );

        assertEquals("Active status is required", exception.getMessage());
        verifyNoInteractions(dishPersistencePort);
    }

    @Test
    void shouldThrowDishNotFoundExceptionWhenDishDoesNotExistOnStatusChange() {

        when(dishPersistencePort.findById(99L)).thenReturn(Optional.empty());

        DishNotFoundException exception = assertThrows(
                DishNotFoundException.class,
                () -> dishUseCase.changeDishStatus(99L, false)
        );

        assertEquals("Dish with id 99 was not found", exception.getMessage());
        verify(dishPersistencePort, never()).saveDish(any(Dish.class));
    }

    @Test
    void shouldThrowNotRestaurantOwnerExceptionWhenChangingStatusOfDishOfAnotherRestaurant() {

        when(dishPersistencePort.findById(10L)).thenReturn(Optional.of(validDish));
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OTHER_USER_ID);

        assertThrows(NotRestaurantOwnerException.class, () -> dishUseCase.changeDishStatus(10L, false));
        verify(dishPersistencePort, never()).saveDish(any(Dish.class));
    }

    @Test
    void shouldListActiveDishesOfRestaurantWhenNoCategoryIsGiven() {

        PageResult<Dish> expectedPage = new PageResult<>(List.of(validDish), 0, 10, 1L, 1);
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(dishPersistencePort.findActiveByRestaurant(1L, 0, 10)).thenReturn(expectedPage);

        PageResult<Dish> actualPage = dishUseCase.findDishesByRestaurant(1L, null, 0, 10);

        assertSame(expectedPage, actualPage);
        verify(dishPersistencePort, never()).findActiveByRestaurantAndCategory(anyLong(), anyLong(), anyInt(), anyInt());
        verifyNoInteractions(authenticatedUserPort, categoryPersistencePort);
    }

    @Test
    void shouldFilterActiveDishesByCategoryWhenCategoryIsGiven() {

        PageResult<Dish> expectedPage = new PageResult<>(List.of(validDish), 1, 5, 6L, 2);
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(dishPersistencePort.findActiveByRestaurantAndCategory(1L, 3L, 1, 5)).thenReturn(expectedPage);

        PageResult<Dish> actualPage = dishUseCase.findDishesByRestaurant(1L, 3L, 1, 5);

        assertSame(expectedPage, actualPage);
        verify(dishPersistencePort, never()).findActiveByRestaurant(anyLong(), anyInt(), anyInt());
    }

    @Test
    void shouldReturnEmptyPageWhenRestaurantHasNoActiveDishes() {

        PageResult<Dish> emptyPage = new PageResult<>(List.of(), 0, 10, 0L, 0);
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(dishPersistencePort.findActiveByRestaurant(1L, 0, 10)).thenReturn(emptyPage);

        PageResult<Dish> actualPage = dishUseCase.findDishesByRestaurant(1L, null, 0, 10);

        assertTrue(actualPage.getContent().isEmpty());
    }

    @Test
    void shouldThrowRestaurantNotFoundExceptionWhenListingDishesOfMissingRestaurant() {

        when(restaurantPersistencePort.findById(99L)).thenReturn(Optional.empty());

        RestaurantNotFoundException exception = assertThrows(
                RestaurantNotFoundException.class,
                () -> dishUseCase.findDishesByRestaurant(99L, null, 0, 10)
        );

        assertEquals("Restaurant with id 99 was not found", exception.getMessage());
        verifyNoInteractions(dishPersistencePort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldRejectInvalidRestaurantIdWhenListingDishes(Long invalidRestaurantId) {

        InvalidDishDataException exception = assertThrows(
                InvalidDishDataException.class,
                () -> dishUseCase.findDishesByRestaurant(invalidRestaurantId, null, 0, 10)
        );

        assertEquals("Restaurant id must be a positive number", exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort, dishPersistencePort);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -5L})
    void shouldRejectInvalidCategoryIdWhenListingDishes(Long invalidCategoryId) {

        InvalidDishDataException exception = assertThrows(
                InvalidDishDataException.class,
                () -> dishUseCase.findDishesByRestaurant(1L, invalidCategoryId, 0, 10)
        );

        assertEquals("Category id must be a positive number", exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort, dishPersistencePort);
    }

    @Test
    void shouldRejectInvalidPaginationWhenListingDishes() {

        InvalidPaginationException exception = assertThrows(
                InvalidPaginationException.class,
                () -> dishUseCase.findDishesByRestaurant(1L, null, 0, 0)
        );

        assertEquals("Page size must be greater than or equal to 1", exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort, dishPersistencePort);
    }

    private void givenRestaurantOwnedByAuthenticatedUser() {

        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(existingRestaurant));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OWNER_ID);
    }
}
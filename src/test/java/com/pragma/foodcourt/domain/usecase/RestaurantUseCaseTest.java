package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.exception.InvalidRestaurantDataException;
import com.pragma.foodcourt.domain.exception.OwnerNotFoundException;
import com.pragma.foodcourt.domain.exception.RestaurantAlreadyExistsException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.exception.UserNotOwnerException;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.model.RoleName;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.foodcourt.domain.spi.IUserExternalPort;
import com.pragma.foodcourt.domain.util.DomainConstants;
import com.pragma.foodcourt.domain.exception.InvalidPaginationException;
import com.pragma.foodcourt.domain.model.PageResult;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class RestaurantUseCaseTest {

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private IUserExternalPort userExternalPort;

    @InjectMocks
    private RestaurantUseCase restaurantUseCase;

    private Restaurant validRestaurant;

    @BeforeEach
    void setUp() {

        validRestaurant = new Restaurant();
        validRestaurant.setName("Hamburgueseria 2015");
        validRestaurant.setNit("900123456");
        validRestaurant.setAddress("Calle 10 # 20-30");
        validRestaurant.setPhone("+573105698325");
        validRestaurant.setUrlLogo("https://public.com/logo.png");
        validRestaurant.setOwnerId(1L);
    }

    @Test
    void shouldCreateRestaurantSuccessfullyWhenDataIsValid() {

        when(restaurantPersistencePort.existsByNit(validRestaurant.getNit())).thenReturn(false);
        when(userExternalPort.findRoleByUserId(1L)).thenReturn(Optional.of(RoleName.OWNER.name()));
        when(restaurantPersistencePort.saveRestaurant(any(Restaurant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Restaurant createdRestaurant = restaurantUseCase.createRestaurant(validRestaurant);

        assertNotNull(createdRestaurant);
        assertEquals("Hamburgueseria 2015", createdRestaurant.getName());
        assertEquals("900123456", createdRestaurant.getNit());
        verify(userExternalPort, times(1)).findRoleByUserId(1L);
        verify(restaurantPersistencePort, times(1)).saveRestaurant(validRestaurant);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Restaurante Central", "La 10 Burger", "7 Mares", "24/7 Grill"})
    void shouldCreateRestaurantSuccessfullyWhenNameIsNotOnlyDigits(String validName) {

        validRestaurant.setName(validName);
        when(restaurantPersistencePort.existsByNit(validRestaurant.getNit())).thenReturn(false);
        when(userExternalPort.findRoleByUserId(1L)).thenReturn(Optional.of(RoleName.OWNER.name()));
        when(restaurantPersistencePort.saveRestaurant(any(Restaurant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Restaurant createdRestaurant = restaurantUseCase.createRestaurant(validRestaurant);

        assertEquals(validName, createdRestaurant.getName());
        verify(restaurantPersistencePort, times(1)).saveRestaurant(validRestaurant);
    }

    @ParameterizedTest
    @ValueSource(strings = {"+573005698325", "3005698325", "1234567890123"})
    void shouldCreateRestaurantSuccessfullyWhenPhoneFormatIsValid(String validPhone) {

        validRestaurant.setPhone(validPhone);
        when(restaurantPersistencePort.existsByNit(validRestaurant.getNit())).thenReturn(false);
        when(userExternalPort.findRoleByUserId(1L)).thenReturn(Optional.of(RoleName.OWNER.name()));
        when(restaurantPersistencePort.saveRestaurant(any(Restaurant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Restaurant createdRestaurant = restaurantUseCase.createRestaurant(validRestaurant);

        assertEquals(validPhone, createdRestaurant.getPhone());
        verify(restaurantPersistencePort, times(1)).saveRestaurant(validRestaurant);
    }

    @Test
    void shouldThrowInvalidRestaurantDataExceptionWhenRestaurantIsNull() {

        assertThrows(InvalidRestaurantDataException.class, () -> restaurantUseCase.createRestaurant(null));
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "123456", " 98765 "})
    void shouldThrowInvalidRestaurantDataExceptionWhenNameIsInvalid(String invalidName) {

        validRestaurant.setName(invalidName);

        assertThrows(InvalidRestaurantDataException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "900ABC123", "900-123", "900.123", "+900123"})
    void shouldThrowInvalidRestaurantDataExceptionWhenNitIsInvalid(String invalidNit) {

        validRestaurant.setNit(invalidNit);

        assertThrows(InvalidRestaurantDataException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowInvalidRestaurantDataExceptionWhenAddressIsBlank(String invalidAddress) {

        validRestaurant.setAddress(invalidAddress);

        assertThrows(InvalidRestaurantDataException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "+", "+5730056983251", "12345678901234", "300-569-8325", "57+3005698325", "300abc1234"})
    void shouldThrowInvalidRestaurantDataExceptionWhenPhoneIsInvalid(String invalidPhone) {

        validRestaurant.setPhone(invalidPhone);

        assertThrows(InvalidRestaurantDataException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowInvalidRestaurantDataExceptionWhenUrlLogoIsBlank(String invalidUrlLogo) {

        validRestaurant.setUrlLogo(invalidUrlLogo);

        assertThrows(InvalidRestaurantDataException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -5L})
    void shouldThrowInvalidRestaurantDataExceptionWhenOwnerIdIsInvalid(Long invalidOwnerId) {

        validRestaurant.setOwnerId(invalidOwnerId);

        assertThrows(InvalidRestaurantDataException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @Test
    void shouldThrowRestaurantAlreadyExistsExceptionWhenNitExists() {

        when(restaurantPersistencePort.existsByNit(validRestaurant.getNit())).thenReturn(true);

        assertThrows(RestaurantAlreadyExistsException.class,
                () -> restaurantUseCase.createRestaurant(validRestaurant));
        verifyNoInteractions(userExternalPort);
        verify(restaurantPersistencePort, never()).saveRestaurant(any());
    }

    @Test
    void shouldThrowOwnerNotFoundExceptionWhenUserDoesNotExist() {

        when(restaurantPersistencePort.existsByNit(validRestaurant.getNit())).thenReturn(false);
        when(userExternalPort.findRoleByUserId(1L)).thenReturn(Optional.empty());

        assertThrows(OwnerNotFoundException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verify(restaurantPersistencePort, never()).saveRestaurant(any());
    }

    @ParameterizedTest
    @EnumSource(value = RoleName.class, names = "OWNER", mode = EnumSource.Mode.EXCLUDE)
    void shouldThrowUserNotOwnerExceptionWhenUserDoesNotHaveOwnerRole(RoleName nonOwnerRole) {

        when(restaurantPersistencePort.existsByNit(validRestaurant.getNit())).thenReturn(false);
        when(userExternalPort.findRoleByUserId(1L)).thenReturn(Optional.of(nonOwnerRole.name()));

        assertThrows(UserNotOwnerException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verify(restaurantPersistencePort, never()).saveRestaurant(any());
    }

    @Test
    void shouldCreateRestaurantWhenNameHasExactlyMaxLength() {

        validRestaurant.setName("a".repeat(DomainConstants.MAX_RESTAURANT_NAME_LENGTH));
        when(restaurantPersistencePort.existsByNit(validRestaurant.getNit())).thenReturn(false);
        when(userExternalPort.findRoleByUserId(1L)).thenReturn(Optional.of(RoleName.OWNER.name()));
        when(restaurantPersistencePort.saveRestaurant(any(Restaurant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Restaurant result = restaurantUseCase.createRestaurant(validRestaurant);

        assertEquals(DomainConstants.MAX_RESTAURANT_NAME_LENGTH, result.getName().length());
    }

    @Test
    void shouldThrowInvalidRestaurantDataExceptionWhenNameExceedsMaxLength() {

        validRestaurant.setName("a".repeat(DomainConstants.MAX_RESTAURANT_NAME_LENGTH + 1));

        InvalidRestaurantDataException exception = assertThrows(
                InvalidRestaurantDataException.class,
                () -> restaurantUseCase.createRestaurant(validRestaurant)
        );

        assertEquals("Restaurant name must have at most 100 characters", exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @Test
    void shouldThrowInvalidRestaurantDataExceptionWhenNitExceedsMaxLength() {

        validRestaurant.setNit("1".repeat(DomainConstants.MAX_NIT_LENGTH + 1));

        assertThrows(InvalidRestaurantDataException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @Test
    void shouldThrowInvalidRestaurantDataExceptionWhenAddressExceedsMaxLength() {

        validRestaurant.setAddress("a".repeat(DomainConstants.MAX_ADDRESS_LENGTH + 1));

        assertThrows(InvalidRestaurantDataException.class, () -> restaurantUseCase.createRestaurant(validRestaurant));
        verifyNoInteractions(restaurantPersistencePort, userExternalPort);
    }

    @Test
    void shouldFindRestaurantByIdWhenItExists() {

        validRestaurant.setId(1L);
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(validRestaurant));

        Restaurant foundRestaurant = restaurantUseCase.findRestaurantById(1L);

        assertEquals(1L, foundRestaurant.getId());
        assertEquals(1L, foundRestaurant.getOwnerId());
        verify(restaurantPersistencePort, times(1)).findById(1L);
    }

    @Test
    void shouldThrowRestaurantNotFoundExceptionWhenRestaurantDoesNotExist() {

        when(restaurantPersistencePort.findById(99L)).thenReturn(Optional.empty());

        RestaurantNotFoundException exception = assertThrows(
                RestaurantNotFoundException.class,
                () -> restaurantUseCase.findRestaurantById(99L)
        );

        assertEquals("Restaurant with id 99 was not found", exception.getMessage());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldThrowInvalidRestaurantDataExceptionWhenRestaurantIdIsNotPositive(Long invalidId) {

        InvalidRestaurantDataException exception = assertThrows(
                InvalidRestaurantDataException.class,
                () -> restaurantUseCase.findRestaurantById(invalidId)
        );

        assertEquals("Restaurant id must be a positive number", exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort);
    }

    @Test
    void shouldReturnRestaurantsPageOrderedByNameFromPersistence() {

        PageResult<Restaurant> expectedPage = new PageResult<>(List.of(validRestaurant), 0, 10, 1L, 1);
        when(restaurantPersistencePort.findAllOrderedByName(0, 10)).thenReturn(expectedPage);

        PageResult<Restaurant> actualPage = restaurantUseCase.findAllRestaurants(0, 10);

        assertSame(expectedPage, actualPage);
        verify(restaurantPersistencePort, times(1)).findAllOrderedByName(0, 10);
        verifyNoInteractions(userExternalPort);
    }

    @Test
    void shouldReturnEmptyPageWhenThereAreNoRestaurants() {

        PageResult<Restaurant> emptyPage = new PageResult<>(List.of(), 0, 10, 0L, 0);
        when(restaurantPersistencePort.findAllOrderedByName(0, 10)).thenReturn(emptyPage);

        PageResult<Restaurant> actualPage = restaurantUseCase.findAllRestaurants(0, 10);

        assertTrue(actualPage.getContent().isEmpty());
        assertEquals(0L, actualPage.getTotalElements());
    }

    @Test
    void shouldRejectNegativePageNumberWithoutQueryingPersistence() {

        InvalidPaginationException exception = assertThrows(
                InvalidPaginationException.class,
                () -> restaurantUseCase.findAllRestaurants(-1, 10)
        );

        assertEquals("Page number must be greater than or equal to 0", exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort);
    }

    @Test
    void shouldRejectPageSizeLowerThanOneWithoutQueryingPersistence() {

        InvalidPaginationException exception = assertThrows(
                InvalidPaginationException.class,
                () -> restaurantUseCase.findAllRestaurants(0, 0)
        );

        assertEquals("Page size must be greater than or equal to 1", exception.getMessage());
        verifyNoInteractions(restaurantPersistencePort);
    }
}
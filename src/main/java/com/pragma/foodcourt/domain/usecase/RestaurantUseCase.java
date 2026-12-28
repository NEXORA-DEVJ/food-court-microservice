package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.api.IRestaurantServicePort;
import com.pragma.foodcourt.domain.exception.InvalidRestaurantDataException;
import com.pragma.foodcourt.domain.exception.OwnerNotFoundException;
import com.pragma.foodcourt.domain.exception.RestaurantAlreadyExistsException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.exception.UserNotOwnerException;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.model.RoleName;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.foodcourt.domain.spi.IUserExternalPort;
import com.pragma.foodcourt.domain.util.DomainConstants;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.domain.util.FieldName;
import com.pragma.foodcourt.domain.util.PaginationValidator;
import com.pragma.foodcourt.domain.util.ResourceName;

public class RestaurantUseCase implements IRestaurantServicePort {

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IUserExternalPort userExternalPort;

    public RestaurantUseCase(IRestaurantPersistencePort restaurantPersistencePort, IUserExternalPort userExternalPort){

        this.restaurantPersistencePort = restaurantPersistencePort;
        this.userExternalPort = userExternalPort;
    }

    @Override
    public Restaurant createRestaurant(Restaurant restaurant){

        validateRestaurantFields(restaurant);
        validateRestaurantUniqueness(restaurant);
        validateOwnerRole(restaurant.getOwnerId());

        return restaurantPersistencePort.saveRestaurant(restaurant);
    }

    @Override
    public Restaurant findRestaurantById(Long id){

        validatePositiveId(id, ResourceName.RESTAURANT);

        return restaurantPersistencePort.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException(
                        DomainMessages.notFoundById(ResourceName.RESTAURANT, id)));
    }

    @Override
    public PageResult<Restaurant> findAllRestaurants(Integer pageNumber, Integer pageSize) {

        PaginationValidator.validate(pageNumber, pageSize);

        return restaurantPersistencePort.findAllOrderedByName(pageNumber, pageSize);
    }

    private void validateRestaurantFields(Restaurant restaurant) {

        if (restaurant == null){

            throw new InvalidRestaurantDataException(DomainMessages.nullData(ResourceName.RESTAURANT));
        }

        validateName(restaurant.getName());
        validateNit(restaurant.getNit());
        validateRequiredText(restaurant.getAddress(), FieldName.ADDRESS);
        validateMaxLength(restaurant.getAddress(), DomainConstants.MAX_ADDRESS_LENGTH, FieldName.ADDRESS);
        validatePhone(restaurant.getPhone());
        validateRequiredText(restaurant.getUrlLogo(), FieldName.LOGO_URL);
        validateMaxLength(restaurant.getUrlLogo(), DomainConstants.MAX_URL_LENGTH, FieldName.LOGO_URL);
        validatePositiveId(restaurant.getOwnerId(), ResourceName.OWNER);
    }

    private void validateRequiredText(String value, FieldName field){

        if (value == null || value.isBlank()){

            throw new InvalidRestaurantDataException(DomainMessages.requiredField(field));
        }
    }

    private void validateName(String name){

        validateRequiredText(name, FieldName.RESTAURANT_NAME);
        validateMaxLength(name, DomainConstants.MAX_RESTAURANT_NAME_LENGTH, FieldName.RESTAURANT_NAME);

        if (name.trim().matches(DomainConstants.NUMERIC_REGEX)){

            throw new InvalidRestaurantDataException(DomainMessages.RESTAURANT_NAME_ONLY_DIGITS);
        }
    }

    private void validateNit(String nit) {

        validateRequiredText(nit, FieldName.NIT);
        validateMaxLength(nit, DomainConstants.MAX_NIT_LENGTH, FieldName.NIT);

        if (!nit.matches(DomainConstants.NUMERIC_REGEX)) {

            throw new InvalidRestaurantDataException(DomainMessages.onlyDigits(FieldName.NIT));
        }
    }

    private void validatePhone(String phone) {

        validateRequiredText(phone, FieldName.PHONE);
        boolean isInvalidLength = phone.length() > DomainConstants.MAX_PHONE_LENGTH;
        boolean isInvalidFormat = !phone.matches(DomainConstants.PHONE_REGEX);

        if (isInvalidLength || isInvalidFormat) {

            throw new InvalidRestaurantDataException(DomainMessages.invalidPhone(DomainConstants.MAX_PHONE_LENGTH));
        }
    }

    private void validatePositiveId(Long id, ResourceName resource) {

        if (id == null || id <= 0) {

            throw new InvalidRestaurantDataException(DomainMessages.invalidId(resource));
        }
    }

    private void validateRestaurantUniqueness(Restaurant restaurant) {

        if (restaurantPersistencePort.existsByNit(restaurant.getNit())) {

            throw new RestaurantAlreadyExistsException(DomainMessages.NIT_ALREADY_EXISTS);
        }
    }

    private void validateOwnerRole(Long ownerId) {

        String userRole = userExternalPort.findRoleByUserId(ownerId)
                .orElseThrow(() -> new OwnerNotFoundException(DomainMessages.notFoundById(ResourceName.OWNER, ownerId)));

        if (!RoleName.OWNER.name().equalsIgnoreCase(userRole)) {

            throw new UserNotOwnerException(DomainMessages.userWithoutRole(ownerId, RoleName.OWNER.name()));
        }
    }

    private void validateMaxLength(String value, int maxLength, FieldName field){

        if (value.length() > maxLength){

            throw new InvalidRestaurantDataException(DomainMessages.maxLengthExceeded(field, maxLength));
        }
    }
}
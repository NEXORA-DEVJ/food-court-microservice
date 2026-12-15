package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.api.IRestaurantServicePort;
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

        if (id == null || id <= 0){

            throw new InvalidRestaurantDataException("Restaurant id must be a positive number");
        }

        return restaurantPersistencePort.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant with id " + id + " was not found"));
    }

    private void validateRestaurantFields(Restaurant restaurant) {

        if (restaurant == null){

            throw new InvalidRestaurantDataException("Restaurant data must not be null");
        }

        validateName(restaurant.getName());
        validateNit(restaurant.getNit());
        validateRequiredText(restaurant.getAddress(), "Address is required");
        validateMaxLength(restaurant.getAddress(), DomainConstants.MAX_ADDRESS_LENGTH, "Address");
        validatePhone(restaurant.getPhone());
        validateRequiredText(restaurant.getUrlLogo(), "Logo URL is required");
        validateMaxLength(restaurant.getUrlLogo(), DomainConstants.MAX_URL_LENGTH, "Logo URL");
        validateOwnerId(restaurant.getOwnerId());
    }

    private void validateRequiredText(String value, String errorMessage){

        if ( value == null || value.isBlank()){

            throw new InvalidRestaurantDataException(errorMessage);
        }
    }

    private void validateName(String name){

        validateRequiredText(name, "Name is required");
        validateMaxLength(name, DomainConstants.MAX_RESTAURANT_NAME_LENGTH, "Restaurant name");

        if (name.trim().matches(DomainConstants.NUMERIC_REGEX)){

            throw new InvalidRestaurantDataException("Restaurant name cannot contain only digits");
        }
    }

    private void validateNit(String nit) {

        validateRequiredText(nit, "NIT is required");
        validateMaxLength(nit, DomainConstants.MAX_NIT_LENGTH, "NIT");

        if (!nit.matches(DomainConstants.NUMERIC_REGEX)) {

            throw new InvalidRestaurantDataException("NIT must contain only digits");
        }
    }

    private void validatePhone(String phone) {

        validateRequiredText(phone, "Phone is required");
        boolean isInvalidLength = phone.length() > DomainConstants.MAX_PHONE_LENGTH;
        boolean isInvalidFormat = !phone.matches(DomainConstants.PHONE_REGEX);

        if (isInvalidLength || isInvalidFormat) {

            throw new InvalidRestaurantDataException("Phone must have at most 13 characters, digits only and optional leading '+'");
        }
    }

    private void validateOwnerId(Long ownerId) {

        if (ownerId == null || ownerId <= 0) {

            throw new InvalidRestaurantDataException("Owner id must be a positive number");
        }
    }

    private void validateRestaurantUniqueness(Restaurant restaurant) {

        if (restaurantPersistencePort.existsByNit(restaurant.getNit())) {

            throw new RestaurantAlreadyExistsException("A restaurant with this NIT already exists");
        }
    }

    private void validateOwnerRole(Long ownerId) {

        String userRole = userExternalPort.findRoleByUserId(ownerId)
                .orElseThrow(() -> new OwnerNotFoundException("Owner user with id " + ownerId + " was not found"));

        if (!RoleName.OWNER.name().equalsIgnoreCase(userRole)) {

            throw new UserNotOwnerException("User with id " + ownerId + " does not have OWNER role");
        }
    }

    private void validateMaxLength(String value, int maxLength, String fieldName){

        if (value.length() > maxLength){

            throw new InvalidRestaurantDataException(fieldName + " must have at most " + maxLength + " characters");
        }
    }
}
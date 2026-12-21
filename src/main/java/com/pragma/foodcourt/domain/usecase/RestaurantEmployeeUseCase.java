package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.api.IRestaurantEmployeeServicePort;
import com.pragma.foodcourt.domain.exception.EmployeeAlreadyAssignedException;
import com.pragma.foodcourt.domain.exception.InvalidRestaurantEmployeeDataException;
import com.pragma.foodcourt.domain.exception.NotRestaurantOwnerException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.model.RestaurantEmployee;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.domain.util.ResourceName;

public class RestaurantEmployeeUseCase implements IRestaurantEmployeeServicePort {

    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public RestaurantEmployeeUseCase(
            IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
            IRestaurantPersistencePort restaurantPersistencePort,
            IAuthenticatedUserPort authenticatedUserPort
    ) {
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public RestaurantEmployee assignEmployee(Long restaurantId, Long employeeId) {

        validatePositiveId(restaurantId, ResourceName.RESTAURANT);
        validatePositiveId(employeeId, ResourceName.EMPLOYEE);
        validateRestaurantOwnership(restaurantId);
        validateEmployeeIsNotAssigned(employeeId);

        return restaurantEmployeePersistencePort.saveRestaurantEmployee(
                new RestaurantEmployee(restaurantId, employeeId));
    }

    private void validatePositiveId(Long id, ResourceName resource) {

        if (id == null || id <= 0) {

            throw new InvalidRestaurantEmployeeDataException(DomainMessages.invalidId(resource));
        }
    }

    private void validateRestaurantOwnership(Long restaurantId) {

        Restaurant restaurant = restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(
                        DomainMessages.notFoundById(ResourceName.RESTAURANT, restaurantId)));

        if (!authenticatedUserPort.getAuthenticatedUserId().equals(restaurant.getOwnerId())) {

            throw new NotRestaurantOwnerException(DomainMessages.NOT_RESTAURANT_OWNER_FOR_EMPLOYEES);
        }
    }

    private void validateEmployeeIsNotAssigned(Long employeeId) {

        if (restaurantEmployeePersistencePort.existsByEmployeeId(employeeId)) {

            throw new EmployeeAlreadyAssignedException(DomainMessages.EMPLOYEE_ALREADY_ASSIGNED);
        }
    }
}
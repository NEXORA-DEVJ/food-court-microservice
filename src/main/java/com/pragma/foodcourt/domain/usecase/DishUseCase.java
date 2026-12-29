package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.api.IDishServicePort;
import com.pragma.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.foodcourt.domain.exception.InvalidDishDataException;
import com.pragma.foodcourt.domain.exception.NotRestaurantOwnerException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.foodcourt.domain.util.DomainConstants;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.domain.util.FieldName;
import com.pragma.foodcourt.domain.util.PaginationValidator;
import com.pragma.foodcourt.domain.util.ResourceName;

public class DishUseCase implements IDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final ICategoryPersistencePort categoryPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public DishUseCase(
            IDishPersistencePort dishPersistencePort,
            IRestaurantPersistencePort restaurantPersistencePort,
            ICategoryPersistencePort categoryPersistencePort,
            IAuthenticatedUserPort authenticatedUserPort
    ) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.categoryPersistencePort = categoryPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public Dish createDish(Dish dish) {

        validateDishFields(dish);
        validateRestaurantOwnership(dish.getRestaurantId());
        validateCategoryExists(dish.getCategoryId());

        dish.setActive(true);

        return dishPersistencePort.saveDish(dish);
    }

    @Override
    public Dish updateDish(Long dishId, Integer price, String description) {

        validatePositiveId(dishId, ResourceName.DISH);
        validateUpdateFields(price, description);

        Dish existingDish = findDishOwnedByAuthenticatedUser(dishId);

        if (price != null) {

            existingDish.setPrice(price);
        }

        if (description != null) {

            existingDish.setDescription(description);
        }

        return dishPersistencePort.saveDish(existingDish);
    }

    @Override
    public Dish changeDishStatus(Long dishId, Boolean active) {

        validatePositiveId(dishId, ResourceName.DISH);
        validateActiveStatus(active);

        Dish existingDish = findDishOwnedByAuthenticatedUser(dishId);
        existingDish.setActive(active);

        return dishPersistencePort.saveDish(existingDish);
    }

    @Override
    public PageResult<Dish> findDishesByRestaurant(Long restaurantId, Long categoryId, Integer pageNumber, Integer pageSize) {

        validatePositiveId(restaurantId, ResourceName.RESTAURANT);
        validateOptionalCategoryId(categoryId);
        PaginationValidator.validate(pageNumber, pageSize);
        findExistingRestaurant(restaurantId);

        if (categoryId == null) {

            return dishPersistencePort.findActiveByRestaurant(restaurantId, pageNumber, pageSize);
        }

        return dishPersistencePort.findActiveByRestaurantAndCategory(restaurantId, categoryId, pageNumber, pageSize);
    }

    private Dish findDishOwnedByAuthenticatedUser(Long dishId) {

        Dish existingDish = dishPersistencePort.findById(dishId)
                .orElseThrow(() -> new DishNotFoundException(DomainMessages.notFoundById(ResourceName.DISH, dishId)));

        validateRestaurantOwnership(existingDish.getRestaurantId());

        return existingDish;
    }

    private void validateOptionalCategoryId(Long categoryId) {

        if (categoryId != null) {

            validatePositiveId(categoryId, ResourceName.CATEGORY);
        }
    }

    private void validateActiveStatus(Boolean active) {

        if (active == null) {

            throw new InvalidDishDataException(DomainMessages.requiredField(FieldName.ACTIVE_STATUS));
        }
    }

    private void validateDishFields(Dish dish) {

        if (dish == null) {

            throw new InvalidDishDataException(DomainMessages.nullData(ResourceName.DISH));
        }

        validateRequiredText(dish.getName(), FieldName.DISH_NAME);
        validateMaxLength(dish.getName(), DomainConstants.MAX_DISH_NAME_LENGTH, FieldName.DISH_NAME);
        validatePrice(dish.getPrice());
        validateRequiredText(dish.getDescription(), FieldName.DESCRIPTION);
        validateMaxLength(dish.getDescription(), DomainConstants.MAX_DISH_DESCRIPTION_LENGTH, FieldName.DESCRIPTION);
        validateRequiredText(dish.getUrlImage(), FieldName.IMAGE_URL);
        validateMaxLength(dish.getUrlImage(), DomainConstants.MAX_URL_LENGTH, FieldName.IMAGE_URL);
        validatePositiveId(dish.getCategoryId(), ResourceName.CATEGORY);
        validatePositiveId(dish.getRestaurantId(), ResourceName.RESTAURANT);
    }

    private void validateUpdateFields(Integer price, String description) {

        if (price == null && description == null) {

            throw new InvalidDishDataException(DomainMessages.DISH_UPDATE_FIELDS_REQUIRED);
        }

        if (price != null) {

            validatePrice(price);
        }

        if (description != null) {

            if (description.isBlank()) {

                throw new InvalidDishDataException(DomainMessages.DESCRIPTION_BLANK);
            }

            validateMaxLength(description, DomainConstants.MAX_DISH_DESCRIPTION_LENGTH, FieldName.DESCRIPTION);
        }
    }

    private void validateRequiredText(String value, FieldName field) {

        if (value == null || value.isBlank()) {

            throw new InvalidDishDataException(DomainMessages.requiredField(field));
        }
    }

    private void validatePrice(Integer price) {

        if (price == null || price < DomainConstants.MIN_DISH_PRICE) {

            throw new InvalidDishDataException(DomainMessages.INVALID_DISH_PRICE);
        }
    }

    private void validatePositiveId(Long id, ResourceName resource) {

        if (id == null || id <= 0) {

            throw new InvalidDishDataException(DomainMessages.invalidId(resource));
        }
    }

    private void validateRestaurantOwnership(Long restaurantId) {

        Restaurant restaurant = findExistingRestaurant(restaurantId);

        if (!authenticatedUserPort.getAuthenticatedUserId().equals(restaurant.getOwnerId())) {

            throw new NotRestaurantOwnerException(DomainMessages.NOT_RESTAURANT_OWNER);
        }
    }

    private Restaurant findExistingRestaurant(Long restaurantId) {

        return restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(
                        DomainMessages.notFoundById(ResourceName.RESTAURANT, restaurantId)));
    }

    private void validateCategoryExists(Long categoryId) {

        if (categoryPersistencePort.findById(categoryId).isEmpty()) {

            throw new CategoryNotFoundException(DomainMessages.notFoundById(ResourceName.CATEGORY, categoryId));
        }
    }

    private void validateMaxLength(String value, int maxLength, FieldName field){

        if (value.length() > maxLength){

            throw new InvalidDishDataException(DomainMessages.maxLengthExceeded(field, maxLength));
        }
    }
}
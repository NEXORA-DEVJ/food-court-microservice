package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.api.IDishServicePort;
import com.pragma.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.foodcourt.domain.exception.InvalidDishDataException;
import com.pragma.foodcourt.domain.exception.NotRestaurantOwnerException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.foodcourt.domain.util.DomainConstants;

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

        validatePositiveId(dishId, "Dish id must be a positive number");
        validateUpdateFields(price, description);

        Dish existingDish = dishPersistencePort.findById(dishId)
                .orElseThrow(() -> new DishNotFoundException("Dish with id " + dishId + " was not found"));

        validateRestaurantOwnership(existingDish.getRestaurantId());

        if (price != null) {

            existingDish.setPrice(price);
        }

        if (description != null) {

            existingDish.setDescription(description);
        }

        return dishPersistencePort.saveDish(existingDish);
    }

    private void validateDishFields(Dish dish) {

        if (dish == null) {

            throw new InvalidDishDataException("Dish data must not be null");
        }

        validateRequiredText(dish.getName(), "Dish name is required");
        validateMaxLength(dish.getName(), DomainConstants.MAX_DISH_NAME_LENGTH, "Dish name");
        validatePrice(dish.getPrice());
        validateRequiredText(dish.getDescription(), "Description is required");
        validateMaxLength(dish.getDescription(), DomainConstants.MAX_DISH_DESCRIPTION_LENGTH, "Description");
        validateRequiredText(dish.getUrlImage(), "Image URL is required");
        validateMaxLength(dish.getUrlImage(), DomainConstants.MAX_URL_LENGTH, "Image URL");
        validatePositiveId(dish.getCategoryId(), "Category id must be a positive number");
        validatePositiveId(dish.getRestaurantId(), "Restaurant id must be a positive number");
    }

    private void validateUpdateFields(Integer price, String description) {

        if (price == null && description == null) {

            throw new InvalidDishDataException("At least price or description must be provided");
        }

        if (price != null) {

            validatePrice(price);
        }

        if (description != null) {

            if (description.isBlank()) {

                throw new InvalidDishDataException("Description cannot be blank");
            }

            validateMaxLength(description, DomainConstants.MAX_DISH_DESCRIPTION_LENGTH, "Description");
        }
    }

    private void validateRequiredText(String value, String errorMessage) {

        if (value == null || value.isBlank()) {

            throw new InvalidDishDataException(errorMessage);
        }
    }

    private void validatePrice(Integer price) {

        if (price == null || price < DomainConstants.MIN_DISH_PRICE) {

            throw new InvalidDishDataException("Dish price must be an integer greater than 0");
        }
    }

    private void validatePositiveId(Long id, String errorMessage) {

        if (id == null || id <= 0) {

            throw new InvalidDishDataException(errorMessage);
        }
    }

    private void validateRestaurantOwnership(Long restaurantId) {

        Restaurant restaurant = restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant with id " + restaurantId + " was not found"));

        if (!authenticatedUserPort.getAuthenticatedUserId().equals(restaurant.getOwnerId())) {

            throw new NotRestaurantOwnerException(DomainConstants.NOT_RESTAURANT_OWNER_MESSAGE);
        }
    }

    private void validateCategoryExists(Long categoryId) {

        if (categoryPersistencePort.findById(categoryId).isEmpty()) {

            throw new CategoryNotFoundException("Category with id " + categoryId + " was not found");
        }
    }

    private void validateMaxLength(String value, int maxLength, String fieldName){

        if (value.length() > maxLength){

            throw new InvalidDishDataException(fieldName + " must have at most " + maxLength + " characters");
        }
    }
}
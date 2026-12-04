package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.api.IDishServicePort;
import com.pragma.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.foodcourt.domain.exception.InvalidDishDataException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.foodcourt.domain.util.DomainConstants;

public class DishUseCase implements IDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final ICategoryPersistencePort categoryPersistencePort;

    public DishUseCase(
            IDishPersistencePort dishPersistencePort,
            IRestaurantPersistencePort restaurantPersistencePort,
            ICategoryPersistencePort categoryPersistencePort
    ) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.categoryPersistencePort = categoryPersistencePort;
    }

    @Override
    public Dish createDish(Dish dish) {

        validateDishFields(dish);
        validateRestaurantExists(dish.getRestaurantId());
        validateCategoryExists(dish.getCategoryId());

        dish.setActive(true);

        return dishPersistencePort.saveDish(dish);
    }

    private void validateDishFields(Dish dish) {

        if (dish == null) {
            throw new InvalidDishDataException("Dish data must not be null");
        }

        validateRequiredText(dish.getName(), "Dish name is required");
        validatePrice(dish.getPrice());
        validateRequiredText(dish.getDescription(), "Description is required");
        validateRequiredText(dish.getUrlImage(), "Image URL is required");
        validatePositiveId(dish.getCategoryId(), "Category id must be a positive number");
        validatePositiveId(dish.getRestaurantId(), "Restaurant id must be a positive number");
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

    private void validateRestaurantExists(Long restaurantId) {

        if (restaurantPersistencePort.findById(restaurantId).isEmpty()) {
            throw new RestaurantNotFoundException("Restaurant with id " + restaurantId + " was not found");
        }
    }

    private void validateCategoryExists(Long categoryId) {

        if (categoryPersistencePort.findById(categoryId).isEmpty()) {
            throw new CategoryNotFoundException("Category with id " + categoryId + " was not found");
        }
    }
}
package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.domain.util.ResourceName;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.CategoryEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.DishEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.IDishEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.ICategoryRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IDishRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DishJpaAdapter implements IDishPersistencePort {

    private final IDishRepository dishRepository;
    private final ICategoryRepository categoryRepository;
    private final IRestaurantRepository restaurantRepository;
    private final IDishEntityMapper dishEntityMapper;

    @Override
    public Dish saveDish(Dish dish) {

        CategoryEntity categoryEntity = categoryRepository.findById(dish.getCategoryId())
                .orElseThrow(() -> new CategoryNotFoundException(
                        DomainMessages.notFoundById(ResourceName.CATEGORY, dish.getCategoryId())));
        RestaurantEntity restaurantEntity = restaurantRepository.findById(dish.getRestaurantId())
                .orElseThrow(() -> new RestaurantNotFoundException(
                        DomainMessages.notFoundById(ResourceName.RESTAURANT, dish.getRestaurantId())));

        DishEntity dishEntity = dishEntityMapper.toEntity(dish);
        dishEntity.setCategory(categoryEntity);
        dishEntity.setRestaurant(restaurantEntity);

        DishEntity savedEntity = dishRepository.save(dishEntity);
        return dishEntityMapper.toDish(savedEntity);
    }

    @Override
    public Optional<Dish> findById(Long id){

        return dishRepository.findById(id).map(dishEntityMapper::toDish);
    }
}
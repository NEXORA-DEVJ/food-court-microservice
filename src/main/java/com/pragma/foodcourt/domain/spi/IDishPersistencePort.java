package com.pragma.foodcourt.domain.spi;

import com.pragma.foodcourt.domain.model.Dish;

import java.util.Optional;

public interface IDishPersistencePort {

    Dish saveDish(Dish dish);

    Optional<Dish> findById(Long id);
}

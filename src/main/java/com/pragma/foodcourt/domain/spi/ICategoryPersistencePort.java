package com.pragma.foodcourt.domain.spi;

import com.pragma.foodcourt.domain.model.Category;

import java.util.Optional;

public interface ICategoryPersistencePort {

    Optional<Category> findById(Long id);
}

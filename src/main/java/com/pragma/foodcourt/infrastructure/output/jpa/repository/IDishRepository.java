package com.pragma.foodcourt.infrastructure.output.jpa.repository;

import com.pragma.foodcourt.infrastructure.output.jpa.entity.DishEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDishRepository extends JpaRepository<DishEntity, Long> {

    Page<DishEntity> findAllByRestaurantIdAndActiveTrueOrderByIdAsc(Long restaurantId, Pageable pageable);

    Page<DishEntity> findAllByRestaurantIdAndCategoryIdAndActiveTrueOrderByIdAsc(
            Long restaurantId,
            Long categoryId,
            Pageable pageable
    );
}
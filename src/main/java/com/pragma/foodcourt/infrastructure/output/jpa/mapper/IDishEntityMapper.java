package com.pragma.foodcourt.infrastructure.output.jpa.mapper;

import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.DishEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE
)
public interface IDishEntityMapper {

    @Mapping(target = "category", ignore = true)
    @Mapping(target = "restaurant", ignore = true)
    DishEntity toEntity(Dish dish);

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "restaurant.id", target = "restaurantId")
    Dish toDish(DishEntity dishEntity);
}
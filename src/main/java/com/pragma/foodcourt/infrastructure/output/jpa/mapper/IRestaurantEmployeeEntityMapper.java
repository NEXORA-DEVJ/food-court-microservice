package com.pragma.foodcourt.infrastructure.output.jpa.mapper;

import com.pragma.foodcourt.domain.model.RestaurantEmployee;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEmployeeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE
)
public interface IRestaurantEmployeeEntityMapper {

    @Mapping(target = "restaurant", ignore = true)
    RestaurantEmployeeEntity toEntity(RestaurantEmployee restaurantEmployee);

    @Mapping(source = "restaurant.id", target = "restaurantId")
    RestaurantEmployee toRestaurantEmployee(RestaurantEmployeeEntity restaurantEmployeeEntity);
}
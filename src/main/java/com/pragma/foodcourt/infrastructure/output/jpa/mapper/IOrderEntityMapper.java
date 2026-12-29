package com.pragma.foodcourt.infrastructure.output.jpa.mapper;

import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderDish;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.OrderDishEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE
)
public interface IOrderEntityMapper {

    @Mapping(target = "restaurant", ignore = true)
    @Mapping(target = "dishes", ignore = true)
    OrderEntity toEntity(Order order);

    @Mapping(source = "restaurant.id", target = "restaurantId")
    Order toOrder(OrderEntity orderEntity);

    @Mapping(source = "dish.id", target = "dishId")
    OrderDish toOrderDish(OrderDishEntity orderDishEntity);
}
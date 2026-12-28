package com.pragma.foodcourt.application.mapper;

import com.pragma.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE
)
public interface IRestaurantResponseMapper {

    RestaurantResponseDto toResponseDto(Restaurant restaurant);

    RestaurantSummaryResponseDto toSummaryResponseDto(Restaurant restaurant);

    PageResponseDto<RestaurantSummaryResponseDto> toSummaryPageResponseDto(PageResult<Restaurant> restaurantPage);
}
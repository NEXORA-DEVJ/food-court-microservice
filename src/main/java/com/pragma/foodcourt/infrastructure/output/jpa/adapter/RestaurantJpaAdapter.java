package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.IRestaurantEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RestaurantJpaAdapter implements IRestaurantPersistencePort {

    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;

    @Override
    public Restaurant saveRestaurant(Restaurant restaurant) {

        RestaurantEntity restaurantEntity = restaurantEntityMapper.toEntity(restaurant);
        RestaurantEntity savedEntity = restaurantRepository.save(restaurantEntity);
        return restaurantEntityMapper.toRestaurant(savedEntity);
    }

    @Override
    public boolean existsByNit(String nit) {

        return restaurantRepository.existsByNit(nit);
    }

    @Override
    public Optional<Restaurant> findById(Long id){

        return restaurantRepository.findById(id).map(restaurantEntityMapper::toRestaurant);
    }

    @Override
    public PageResult<Restaurant> findAllOrderedByName(int pageNumber, int pageSize) {

        Page<RestaurantEntity> restaurantPage =
                restaurantRepository.findAllByOrderByNameAsc(PageRequest.of(pageNumber, pageSize));

        return new PageResult<>(
                restaurantPage.getContent().stream().map(restaurantEntityMapper::toRestaurant).toList(),
                restaurantPage.getNumber(),
                restaurantPage.getSize(),
                restaurantPage.getTotalElements(),
                restaurantPage.getTotalPages()
        );
    }
}
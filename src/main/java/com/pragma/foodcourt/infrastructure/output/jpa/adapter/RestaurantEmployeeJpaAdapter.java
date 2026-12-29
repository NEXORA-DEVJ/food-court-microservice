package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.RestaurantEmployee;
import com.pragma.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.domain.util.ResourceName;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEmployeeEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.IRestaurantEmployeeEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantEmployeeRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RestaurantEmployeeJpaAdapter implements IRestaurantEmployeePersistencePort {

    private final IRestaurantEmployeeRepository restaurantEmployeeRepository;
    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEmployeeEntityMapper restaurantEmployeeEntityMapper;

    @Override
    public RestaurantEmployee saveRestaurantEmployee(RestaurantEmployee restaurantEmployee) {

        RestaurantEntity restaurantEntity = restaurantRepository.findById(restaurantEmployee.getRestaurantId())
                .orElseThrow(() -> new RestaurantNotFoundException(
                        DomainMessages.notFoundById(ResourceName.RESTAURANT, restaurantEmployee.getRestaurantId())));

        RestaurantEmployeeEntity restaurantEmployeeEntity = restaurantEmployeeEntityMapper.toEntity(restaurantEmployee);
        restaurantEmployeeEntity.setRestaurant(restaurantEntity);

        RestaurantEmployeeEntity savedEntity = restaurantEmployeeRepository.save(restaurantEmployeeEntity);
        return restaurantEmployeeEntityMapper.toRestaurantEmployee(savedEntity);
    }

    @Override
    public boolean existsByEmployeeId(Long employeeId) {

        return restaurantEmployeeRepository.existsByEmployeeId(employeeId);
    }

    @Override
    public Optional<RestaurantEmployee> findByEmployeeId(Long employeeId) {

        return restaurantEmployeeRepository.findByEmployeeId(employeeId)
                .map(restaurantEmployeeEntityMapper::toRestaurantEmployee);
    }
}
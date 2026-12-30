package com.pragma.foodcourt.infrastructure.configuration;

import com.pragma.foodcourt.domain.api.IDishServicePort;
import com.pragma.foodcourt.domain.api.IOrderDeliveryServicePort;
import com.pragma.foodcourt.domain.api.IOrderServicePort;
import com.pragma.foodcourt.domain.api.IRestaurantEmployeeServicePort;
import com.pragma.foodcourt.domain.api.IRestaurantServicePort;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.foodcourt.domain.spi.IOrderTracePort;
import com.pragma.foodcourt.domain.spi.IPinGeneratorPort;
import com.pragma.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.foodcourt.domain.spi.ISmsNotificationPort;
import com.pragma.foodcourt.domain.spi.IUserExternalPort;
import com.pragma.foodcourt.domain.usecase.DishUseCase;
import com.pragma.foodcourt.domain.usecase.OrderDeliveryUseCase;
import com.pragma.foodcourt.domain.usecase.OrderUseCase;
import com.pragma.foodcourt.domain.usecase.RestaurantEmployeeUseCase;
import com.pragma.foodcourt.domain.usecase.RestaurantUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public IRestaurantServicePort restaurantServicePort(
            IRestaurantPersistencePort restaurantPersistencePort,
            IUserExternalPort userExternalPort){

        return new RestaurantUseCase(restaurantPersistencePort, userExternalPort);
    }

    @Bean
    public IDishServicePort dishServicePort(
            IDishPersistencePort dishPersistencePort,
            IRestaurantPersistencePort restaurantPersistencePort,
            ICategoryPersistencePort categoryPersistencePort,
            IAuthenticatedUserPort authenticatedUserPort
    ){

        return new DishUseCase(dishPersistencePort, restaurantPersistencePort,
                categoryPersistencePort, authenticatedUserPort);
    }

    @Bean
    public IRestaurantEmployeeServicePort restaurantEmployeeServicePort(
            IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
            IRestaurantPersistencePort restaurantPersistencePort,
            IAuthenticatedUserPort authenticatedUserPort
    ){

        return new RestaurantEmployeeUseCase(restaurantEmployeePersistencePort, restaurantPersistencePort,
                authenticatedUserPort);
    }

    @Bean
    public IOrderServicePort orderServicePort(
            IOrderPersistencePort orderPersistencePort,
            IDishPersistencePort dishPersistencePort,
            IRestaurantPersistencePort restaurantPersistencePort,
            IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
            IAuthenticatedUserPort authenticatedUserPort,
            IOrderTracePort orderTracePort
    ){

        return new OrderUseCase(orderPersistencePort, dishPersistencePort, restaurantPersistencePort,
                restaurantEmployeePersistencePort, authenticatedUserPort, orderTracePort);
    }

    @Bean
    public IOrderDeliveryServicePort orderDeliveryServicePort(
            IOrderPersistencePort orderPersistencePort,
            IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
            IAuthenticatedUserPort authenticatedUserPort,
            IUserExternalPort userExternalPort,
            IPinGeneratorPort pinGeneratorPort,
            ISmsNotificationPort smsNotificationPort,
            IOrderTracePort orderTracePort
    ){

        return new OrderDeliveryUseCase(orderPersistencePort, restaurantEmployeePersistencePort,
                authenticatedUserPort, userExternalPort, pinGeneratorPort, smsNotificationPort, orderTracePort);
    }
}
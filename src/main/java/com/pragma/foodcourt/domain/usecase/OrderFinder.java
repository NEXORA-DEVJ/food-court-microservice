package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.exception.EmployeeWithoutRestaurantException;
import com.pragma.foodcourt.domain.exception.InvalidOrderDataException;
import com.pragma.foodcourt.domain.exception.OrderFromAnotherRestaurantException;
import com.pragma.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.domain.util.ResourceName;

class OrderFinder {

    private final IOrderPersistencePort orderPersistencePort;
    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    OrderFinder(
            IOrderPersistencePort orderPersistencePort,
            IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
            IAuthenticatedUserPort authenticatedUserPort
    ) {
        this.orderPersistencePort = orderPersistencePort;
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    Long findRestaurantOfAuthenticatedEmployee() {

        Long employeeId = authenticatedUserPort.getAuthenticatedUserId();

        return restaurantEmployeePersistencePort.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EmployeeWithoutRestaurantException(DomainMessages.EMPLOYEE_WITHOUT_RESTAURANT))
                .getRestaurantId();
    }

    Order findOrder(Long orderId) {

        validateOrderId(orderId);

        return orderPersistencePort.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(DomainMessages.notFoundById(ResourceName.ORDER, orderId)));
    }

    Order findOrderOfEmployeeRestaurant(Long orderId) {

        validateOrderId(orderId);

        Long restaurantId = findRestaurantOfAuthenticatedEmployee();
        Order order = findOrder(orderId);

        if (!restaurantId.equals(order.getRestaurantId())) {

            throw new OrderFromAnotherRestaurantException(DomainMessages.ORDER_FROM_ANOTHER_RESTAURANT);
        }

        return order;
    }

    private void validateOrderId(Long orderId) {

        if (orderId == null || orderId <= 0) {

            throw new InvalidOrderDataException(DomainMessages.invalidId(ResourceName.ORDER));
        }
    }
}
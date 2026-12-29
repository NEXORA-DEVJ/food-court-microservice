package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.api.IOrderServicePort;
import com.pragma.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.foodcourt.domain.exception.EmployeeWithoutRestaurantException;
import com.pragma.foodcourt.domain.exception.InvalidOrderDataException;
import com.pragma.foodcourt.domain.exception.OrderFromAnotherRestaurantException;
import com.pragma.foodcourt.domain.exception.OrderInProcessException;
import com.pragma.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.foodcourt.domain.exception.OrderNotPendingException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderDish;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.foodcourt.domain.util.DomainConstants;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.domain.util.FieldName;
import com.pragma.foodcourt.domain.util.PaginationValidator;
import com.pragma.foodcourt.domain.util.ResourceName;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OrderUseCase implements IOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public OrderUseCase(
            IOrderPersistencePort orderPersistencePort,
            IDishPersistencePort dishPersistencePort,
            IRestaurantPersistencePort restaurantPersistencePort,
            IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
            IAuthenticatedUserPort authenticatedUserPort
    ) {
        this.orderPersistencePort = orderPersistencePort;
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public Order createOrder(Order order) {

        validateOrderFields(order);

        Long clientId = authenticatedUserPort.getAuthenticatedUserId();
        validateClientHasNoOrderInProcess(clientId);
        validateRestaurantExists(order.getRestaurantId());
        order.getDishes().forEach(orderDish -> validateDishCanBeOrdered(orderDish.getDishId(), order.getRestaurantId()));

        order.setClientId(clientId);
        order.setDate(LocalDateTime.now(ZoneId.of(DomainConstants.TIME_ZONE_ID)));
        order.setStatus(OrderStatus.PENDING);
        order.setEmployeeId(null);

        return orderPersistencePort.saveOrder(order);
    }

    @Override
    public PageResult<Order> findOrdersByStatus(OrderStatus status, Integer pageNumber, Integer pageSize) {

        validateStatusFilter(status);
        PaginationValidator.validate(pageNumber, pageSize);

        Long restaurantId = findRestaurantOfEmployee(authenticatedUserPort.getAuthenticatedUserId());

        return orderPersistencePort.findByRestaurantAndStatus(restaurantId, status, pageNumber, pageSize);
    }

    @Override
    public Order assignOrder(Long orderId) {

        validatePositiveId(orderId, ResourceName.ORDER);

        Long employeeId = authenticatedUserPort.getAuthenticatedUserId();
        Long restaurantId = findRestaurantOfEmployee(employeeId);
        Order order = findOrderOfRestaurant(orderId, restaurantId);

        if (order.getStatus() != OrderStatus.PENDING) {

            throw new OrderNotPendingException(DomainMessages.ORDER_NOT_PENDING);
        }

        order.setEmployeeId(employeeId);
        order.setStatus(OrderStatus.IN_PREPARATION);

        return orderPersistencePort.updateOrder(order);
    }

    private void validateStatusFilter(OrderStatus status) {

        if (status == null) {

            throw new InvalidOrderDataException(DomainMessages.requiredField(FieldName.ORDER_STATUS));
        }
    }

    private Long findRestaurantOfEmployee(Long employeeId) {

        return restaurantEmployeePersistencePort.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EmployeeWithoutRestaurantException(DomainMessages.EMPLOYEE_WITHOUT_RESTAURANT))
                .getRestaurantId();
    }

    private Order findOrderOfRestaurant(Long orderId, Long restaurantId) {

        Order order = orderPersistencePort.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(DomainMessages.notFoundById(ResourceName.ORDER, orderId)));

        if (!restaurantId.equals(order.getRestaurantId())) {

            throw new OrderFromAnotherRestaurantException(DomainMessages.ORDER_FROM_ANOTHER_RESTAURANT);
        }

        return order;
    }

    private void validateOrderFields(Order order) {

        if (order == null) {

            throw new InvalidOrderDataException(DomainMessages.nullData(ResourceName.ORDER));
        }

        validatePositiveId(order.getRestaurantId(), ResourceName.RESTAURANT);
        validateOrderDishes(order.getDishes());
    }

    private void validateOrderDishes(List<OrderDish> dishes) {

        if (dishes == null || dishes.isEmpty()) {

            throw new InvalidOrderDataException(DomainMessages.ORDER_DISHES_REQUIRED);
        }

        Set<Long> dishIds = new HashSet<>();

        for (OrderDish orderDish : dishes) {

            validateOrderDish(orderDish);

            if (!dishIds.add(orderDish.getDishId())) {

                throw new InvalidOrderDataException(DomainMessages.DUPLICATED_ORDER_DISH);
            }
        }
    }

    private void validateOrderDish(OrderDish orderDish) {

        if (orderDish == null) {

            throw new InvalidOrderDataException(DomainMessages.nullData(ResourceName.DISH));
        }

        validatePositiveId(orderDish.getDishId(), ResourceName.DISH);

        if (orderDish.getQuantity() == null || orderDish.getQuantity() < DomainConstants.MIN_DISH_QUANTITY) {

            throw new InvalidOrderDataException(
                    DomainMessages.minimumValue(FieldName.QUANTITY, DomainConstants.MIN_DISH_QUANTITY));
        }
    }

    private void validatePositiveId(Long id, ResourceName resource) {

        if (id == null || id <= 0) {

            throw new InvalidOrderDataException(DomainMessages.invalidId(resource));
        }
    }

    private void validateClientHasNoOrderInProcess(Long clientId) {

        if (orderPersistencePort.existsByClientIdAndStatusIn(clientId, OrderStatus.inProcessStatuses())) {

            throw new OrderInProcessException(DomainMessages.ORDER_IN_PROCESS);
        }
    }

    private void validateRestaurantExists(Long restaurantId) {

        if (restaurantPersistencePort.findById(restaurantId).isEmpty()) {

            throw new RestaurantNotFoundException(DomainMessages.notFoundById(ResourceName.RESTAURANT, restaurantId));
        }
    }

    private void validateDishCanBeOrdered(Long dishId, Long restaurantId) {

        Dish dish = dishPersistencePort.findById(dishId)
                .orElseThrow(() -> new DishNotFoundException(DomainMessages.notFoundById(ResourceName.DISH, dishId)));

        if (!restaurantId.equals(dish.getRestaurantId())) {

            throw new InvalidOrderDataException(DomainMessages.DISH_FROM_ANOTHER_RESTAURANT);
        }

        if (!dish.isActive()) {

            throw new InvalidOrderDataException(DomainMessages.dishNotAvailable(dishId));
        }
    }
}
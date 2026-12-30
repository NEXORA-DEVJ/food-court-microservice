package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.api.IOrderDeliveryServicePort;
import com.pragma.foodcourt.domain.exception.ClientNotFoundException;
import com.pragma.foodcourt.domain.exception.NotAssignedEmployeeException;
import com.pragma.foodcourt.domain.exception.OrderNotInPreparationException;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.foodcourt.domain.spi.IPinGeneratorPort;
import com.pragma.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.foodcourt.domain.spi.ISmsNotificationPort;
import com.pragma.foodcourt.domain.spi.IUserExternalPort;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.domain.util.ResourceName;

public class OrderDeliveryUseCase implements IOrderDeliveryServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;
    private final IUserExternalPort userExternalPort;
    private final IPinGeneratorPort pinGeneratorPort;
    private final ISmsNotificationPort smsNotificationPort;
    private final OrderFinder orderFinder;

    public OrderDeliveryUseCase(
            IOrderPersistencePort orderPersistencePort,
            IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
            IAuthenticatedUserPort authenticatedUserPort,
            IUserExternalPort userExternalPort,
            IPinGeneratorPort pinGeneratorPort,
            ISmsNotificationPort smsNotificationPort
    ) {
        this.orderPersistencePort = orderPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
        this.userExternalPort = userExternalPort;
        this.pinGeneratorPort = pinGeneratorPort;
        this.smsNotificationPort = smsNotificationPort;
        this.orderFinder = new OrderFinder(
                orderPersistencePort, restaurantEmployeePersistencePort, authenticatedUserPort);
    }

    @Override
    public Order markOrderAsReady(Long orderId) {

        Order order = orderFinder.findOrder(orderId);
        validateAssignedEmployee(order);
        validateInPreparation(order);
        String clientPhone = findClientPhone(order.getClientId());

        order.setPin(pinGeneratorPort.generatePin());
        order.setStatus(OrderStatus.READY);
        Order readyOrder = orderPersistencePort.updateOrder(order);

        smsNotificationPort.sendSms(clientPhone, DomainMessages.orderReadySms(orderId, order.getPin()));

        return readyOrder;
    }

    private void validateAssignedEmployee(Order order) {

        Long employeeId = authenticatedUserPort.getAuthenticatedUserId();

        if (!employeeId.equals(order.getEmployeeId())) {

            throw new NotAssignedEmployeeException(DomainMessages.NOT_ASSIGNED_EMPLOYEE);
        }
    }

    private void validateInPreparation(Order order) {

        if (order.getStatus() != OrderStatus.IN_PREPARATION) {

            throw new OrderNotInPreparationException(DomainMessages.ORDER_NOT_IN_PREPARATION);
        }
    }

    private String findClientPhone(Long clientId) {

        return userExternalPort.findPhoneByUserId(clientId)
                .orElseThrow(() -> new ClientNotFoundException(DomainMessages.notFoundById(ResourceName.CLIENT, clientId)));
    }
}
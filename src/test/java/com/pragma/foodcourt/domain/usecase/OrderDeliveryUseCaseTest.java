package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.exception.ClientNotFoundException;
import com.pragma.foodcourt.domain.exception.EmployeeWithoutRestaurantException;
import com.pragma.foodcourt.domain.exception.ExternalServiceException;
import com.pragma.foodcourt.domain.exception.IncorrectOrderPinException;
import com.pragma.foodcourt.domain.exception.InvalidOrderDataException;
import com.pragma.foodcourt.domain.exception.NotAssignedEmployeeException;
import com.pragma.foodcourt.domain.exception.OrderFromAnotherRestaurantException;
import com.pragma.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.foodcourt.domain.exception.OrderNotInPreparationException;
import com.pragma.foodcourt.domain.exception.OrderNotReadyException;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.model.RestaurantEmployee;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.foodcourt.domain.spi.IOrderTracePort;
import com.pragma.foodcourt.domain.spi.IPinGeneratorPort;
import com.pragma.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.foodcourt.domain.spi.ISmsNotificationPort;
import com.pragma.foodcourt.domain.spi.IUserExternalPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderDeliveryUseCaseTest {

    private static final Long ORDER_ID = 30L;
    private static final Long CLIENT_ID = 9L;
    private static final Long EMPLOYEE_ID = 20L;
    private static final Long OTHER_EMPLOYEE_ID = 21L;
    private static final String CLIENT_PHONE = "+573001112233";
    private static final Long RESTAURANT_ID = 5L;
    private static final Long OTHER_RESTAURANT_ID = 6L;
    private static final String PIN = "012345";
    private static final String WRONG_PIN = "999999";
    private static final String READY_SMS = "Your order 30 is ready. Claim it with PIN 012345";

    @Mock
    private IOrderPersistencePort orderPersistencePort;

    @Mock
    private IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;

    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    @Mock
    private IUserExternalPort userExternalPort;

    @Mock
    private IPinGeneratorPort pinGeneratorPort;

    @Mock
    private ISmsNotificationPort smsNotificationPort;

    @Mock
    private IOrderTracePort orderTracePort;

    @InjectMocks
    private OrderDeliveryUseCase orderDeliveryUseCase;

    @Test
    void shouldMarkOrderAsReadyWithPinAndNotifyClient() {

        givenStoredOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID);
        givenOrderCanBeNotified();

        Order readyOrder = orderDeliveryUseCase.markOrderAsReady(ORDER_ID);

        assertEquals(OrderStatus.READY, readyOrder.getStatus());
        assertEquals(PIN, readyOrder.getPin());
        InOrder inOrder = inOrder(orderPersistencePort, smsNotificationPort, orderTracePort);
        inOrder.verify(orderPersistencePort).updateOrder(readyOrder);
        inOrder.verify(smsNotificationPort).sendSms(CLIENT_PHONE, READY_SMS);
        inOrder.verify(orderTracePort).registerStatusChange(readyOrder, OrderStatus.IN_PREPARATION);
    }

    @Test
    void shouldRejectMarkingAsReadyWhenEmployeeIsNotTheAssignedOne() {

        givenStoredOrder(OrderStatus.IN_PREPARATION, OTHER_EMPLOYEE_ID);

        NotAssignedEmployeeException exception = assertThrows(
                NotAssignedEmployeeException.class,
                () -> orderDeliveryUseCase.markOrderAsReady(ORDER_ID)
        );

        assertEquals("Only the employee assigned to the order can mark it as ready", exception.getMessage());
        verifyOrderWasNotTouched();
    }

    @Test
    void shouldRejectMarkingAsReadyWhenNobodyTookTheOrder() {

        givenStoredOrder(OrderStatus.PENDING, null);

        assertThrows(NotAssignedEmployeeException.class, () -> orderDeliveryUseCase.markOrderAsReady(ORDER_ID));

        verifyOrderWasNotTouched();
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = "IN_PREPARATION", mode = EnumSource.Mode.EXCLUDE)
    void shouldRejectMarkingAsReadyWhenOrderIsNotInPreparation(OrderStatus status) {

        givenStoredOrder(status, EMPLOYEE_ID);

        OrderNotInPreparationException exception = assertThrows(
                OrderNotInPreparationException.class,
                () -> orderDeliveryUseCase.markOrderAsReady(ORDER_ID)
        );

        assertEquals("Only orders in preparation can be marked as ready", exception.getMessage());
        verifyOrderWasNotTouched();
    }

    @Test
    void shouldThrowOrderNotFoundExceptionWhenOrderDoesNotExist() {

        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.empty());

        OrderNotFoundException exception = assertThrows(
                OrderNotFoundException.class,
                () -> orderDeliveryUseCase.markOrderAsReady(ORDER_ID)
        );

        assertEquals("Order with id 30 was not found", exception.getMessage());
        verifyOrderWasNotTouched();
    }

    @Test
    void shouldRejectInvalidOrderId() {

        assertThrows(InvalidOrderDataException.class, () -> orderDeliveryUseCase.markOrderAsReady(0L));

        verifyNoInteractions(orderPersistencePort, authenticatedUserPort, smsNotificationPort);
    }

    @Test
    void shouldNotUpdateOrderWhenClientPhoneIsNotFound() {

        givenStoredOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID);
        when(userExternalPort.findPhoneByUserId(CLIENT_ID)).thenReturn(Optional.empty());

        ClientNotFoundException exception = assertThrows(
                ClientNotFoundException.class,
                () -> orderDeliveryUseCase.markOrderAsReady(ORDER_ID)
        );

        assertEquals("Client with id 9 was not found", exception.getMessage());
        verifyOrderWasNotTouched();
    }

    @Test
    void shouldPropagateErrorWhenSmsCannotBeSent() {

        givenStoredOrder(OrderStatus.IN_PREPARATION, EMPLOYEE_ID);
        givenOrderCanBeNotified();
        doThrow(new ExternalServiceException("Error communicating with messaging service"))
                .when(smsNotificationPort).sendSms(CLIENT_PHONE, READY_SMS);

        assertThrows(ExternalServiceException.class, () -> orderDeliveryUseCase.markOrderAsReady(ORDER_ID));

        verifyNoInteractions(orderTracePort);
    }

    @Test
    void shouldDeliverReadyOrderWhenPinMatches() {

        Order storedOrder = givenOrderToDeliver(OrderStatus.READY);
        when(orderPersistencePort.updateOrder(storedOrder)).thenReturn(storedOrder);

        Order deliveredOrder = orderDeliveryUseCase.deliverOrder(ORDER_ID, PIN);

        assertEquals(OrderStatus.DELIVERED, deliveredOrder.getStatus());
        verify(orderPersistencePort).updateOrder(storedOrder);
        verify(orderTracePort).registerStatusChange(storedOrder, OrderStatus.READY);
    }

    @Test
    void shouldLetAnotherEmployeeOfTheSameRestaurantDeliverTheOrder() {

        Order storedOrder = givenOrderToDeliver(OrderStatus.READY);
        storedOrder.setEmployeeId(OTHER_EMPLOYEE_ID);
        when(orderPersistencePort.updateOrder(storedOrder)).thenReturn(storedOrder);

        Order deliveredOrder = orderDeliveryUseCase.deliverOrder(ORDER_ID, PIN);

        assertEquals(OrderStatus.DELIVERED, deliveredOrder.getStatus());
        assertEquals(OTHER_EMPLOYEE_ID, deliveredOrder.getEmployeeId());
    }

    @Test
    void shouldRejectDeliveryWhenPinDoesNotMatch() {

        Order storedOrder = givenOrderToDeliver(OrderStatus.READY);

        IncorrectOrderPinException exception = assertThrows(
                IncorrectOrderPinException.class,
                () -> orderDeliveryUseCase.deliverOrder(ORDER_ID, WRONG_PIN)
        );

        assertEquals("PIN does not match the one sent to the client", exception.getMessage());
        assertEquals(OrderStatus.READY, storedOrder.getStatus());
        verifyOrderWasNotTouched();
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = "READY", mode = EnumSource.Mode.EXCLUDE)
    void shouldRejectDeliveryWhenOrderIsNotReady(OrderStatus status) {

        givenOrderToDeliver(status);

        OrderNotReadyException exception = assertThrows(
                OrderNotReadyException.class,
                () -> orderDeliveryUseCase.deliverOrder(ORDER_ID, PIN)
        );

        assertEquals("Only ready orders can be delivered", exception.getMessage());
        verifyOrderWasNotTouched();
    }

    @Test
    void shouldRejectDeliveryWhenOrderBelongsToAnotherRestaurant() {

        givenOrderToDeliver(OrderStatus.READY).setRestaurantId(OTHER_RESTAURANT_ID);

        assertThrows(
                OrderFromAnotherRestaurantException.class,
                () -> orderDeliveryUseCase.deliverOrder(ORDER_ID, PIN)
        );

        verifyOrderWasNotTouched();
    }

    @Test
    void shouldRejectDeliveryWhenEmployeeHasNoRestaurant() {

        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(EMPLOYEE_ID);
        when(restaurantEmployeePersistencePort.findByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.empty());

        assertThrows(
                EmployeeWithoutRestaurantException.class,
                () -> orderDeliveryUseCase.deliverOrder(ORDER_ID, PIN)
        );

        verifyOrderWasNotTouched();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void shouldRejectDeliveryWithoutPin(String pin) {

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderDeliveryUseCase.deliverOrder(ORDER_ID, pin)
        );

        assertEquals("PIN is required", exception.getMessage());
        verifyNoInteractions(orderPersistencePort);
    }

    private Order givenOrderToDeliver(OrderStatus status) {

        Order order = givenStoredOrder(status, EMPLOYEE_ID);
        order.setPin(PIN);
        when(restaurantEmployeePersistencePort.findByEmployeeId(EMPLOYEE_ID))
                .thenReturn(Optional.of(new RestaurantEmployee(RESTAURANT_ID, EMPLOYEE_ID)));

        return order;
    }

    private Order givenStoredOrder(OrderStatus status, Long assignedEmployeeId) {

        Order order = new Order();
        order.setId(ORDER_ID);
        order.setClientId(CLIENT_ID);
        order.setRestaurantId(RESTAURANT_ID);
        order.setStatus(status);
        order.setEmployeeId(assignedEmployeeId);
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(EMPLOYEE_ID);

        return order;
    }

    private void givenOrderCanBeNotified() {

        when(userExternalPort.findPhoneByUserId(CLIENT_ID)).thenReturn(Optional.of(CLIENT_PHONE));
        when(pinGeneratorPort.generatePin()).thenReturn(PIN);
        when(orderPersistencePort.updateOrder(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void verifyOrderWasNotTouched() {

        verify(orderPersistencePort, never()).updateOrder(any(Order.class));
        verifyNoInteractions(smsNotificationPort, pinGeneratorPort, orderTracePort);
    }
}
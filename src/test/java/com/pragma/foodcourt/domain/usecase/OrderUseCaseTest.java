package com.pragma.foodcourt.domain.usecase;

import com.pragma.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.foodcourt.domain.exception.EmployeeWithoutRestaurantException;
import com.pragma.foodcourt.domain.exception.InvalidPaginationException;
import com.pragma.foodcourt.domain.exception.InvalidOrderDataException;
import com.pragma.foodcourt.domain.exception.OrderFromAnotherRestaurantException;
import com.pragma.foodcourt.domain.exception.NotOrderClientException;
import com.pragma.foodcourt.domain.exception.OrderInProcessException;
import com.pragma.foodcourt.domain.exception.OrderNotCancellableException;
import com.pragma.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.foodcourt.domain.exception.OrderNotPendingException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Dish;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderDish;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.model.Restaurant;
import com.pragma.foodcourt.domain.model.RestaurantEmployee;
import com.pragma.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.foodcourt.domain.spi.IOrderTracePort;
import com.pragma.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.foodcourt.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderUseCaseTest {

    private static final Long CLIENT_ID = 9L;
    private static final Long OTHER_CLIENT_ID = 10L;
    private static final Long EMPLOYEE_ID = 20L;
    private static final Long OTHER_EMPLOYEE_ID = 21L;
    private static final Long ORDER_ID = 30L;
    private static final Long RESTAURANT_ID = 1L;
    private static final Long OTHER_RESTAURANT_ID = 2L;
    private static final Long FIRST_DISH_ID = 10L;
    private static final Long SECOND_DISH_ID = 11L;

    @Mock
    private IOrderPersistencePort orderPersistencePort;

    @Mock
    private IDishPersistencePort dishPersistencePort;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;

    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    @Mock
    private IOrderTracePort orderTracePort;

    @InjectMocks
    private OrderUseCase orderUseCase;

    private Order order;

    @BeforeEach
    void setUp() {

        order = new Order();
        order.setRestaurantId(RESTAURANT_ID);
        order.setDishes(new ArrayList<>(List.of(
                new OrderDish(FIRST_DISH_ID, 2),
                new OrderDish(SECOND_DISH_ID, 1)
        )));
    }

    @Test
    void shouldCreatePendingOrderForAuthenticatedClient() {

        givenClientWithoutOrderInProcess();
        givenExistingRestaurant();
        when(dishPersistencePort.findById(FIRST_DISH_ID)).thenReturn(Optional.of(buildDish(FIRST_DISH_ID, RESTAURANT_ID, true)));
        when(dishPersistencePort.findById(SECOND_DISH_ID)).thenReturn(Optional.of(buildDish(SECOND_DISH_ID, RESTAURANT_ID, true)));
        when(orderPersistencePort.saveOrder(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        LocalDateTime before = LocalDateTime.now().minusMinutes(1);

        orderUseCase.createOrder(order);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderPersistencePort, times(1)).saveOrder(captor.capture());
        Order savedOrder = captor.getValue();
        verify(orderTracePort).registerStatusChange(savedOrder, null);
        assertEquals(CLIENT_ID, savedOrder.getClientId());
        assertEquals(RESTAURANT_ID, savedOrder.getRestaurantId());
        assertEquals(OrderStatus.PENDING, savedOrder.getStatus());
        assertNull(savedOrder.getEmployeeId());
        assertEquals(2, savedOrder.getDishes().size());
        assertTrue(savedOrder.getDate().isAfter(before));
    }

    @Test
    void shouldAskOnlyForOrdersPendingInPreparationOrReady() {

        givenClientWithoutOrderInProcess();
        givenExistingRestaurant();
        when(dishPersistencePort.findById(FIRST_DISH_ID)).thenReturn(Optional.of(buildDish(FIRST_DISH_ID, RESTAURANT_ID, true)));
        when(dishPersistencePort.findById(SECOND_DISH_ID)).thenReturn(Optional.of(buildDish(SECOND_DISH_ID, RESTAURANT_ID, true)));

        orderUseCase.createOrder(order);

        verify(orderPersistencePort, times(1)).existsByClientIdAndStatusIn(
                CLIENT_ID, List.of(OrderStatus.PENDING, OrderStatus.IN_PREPARATION, OrderStatus.READY));
    }

    @Test
    void shouldThrowOrderInProcessExceptionWhenClientAlreadyHasAnOrderInProcess() {

        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(CLIENT_ID);
        when(orderPersistencePort.existsByClientIdAndStatusIn(CLIENT_ID, OrderStatus.inProcessStatuses()))
                .thenReturn(true);

        OrderInProcessException exception = assertThrows(
                OrderInProcessException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Client already has an order in process", exception.getMessage());
        verify(orderPersistencePort, never()).saveOrder(any(Order.class));
        verifyNoInteractions(restaurantPersistencePort, dishPersistencePort);
    }

    @Test
    void shouldThrowRestaurantNotFoundExceptionWhenRestaurantDoesNotExist() {

        givenClientWithoutOrderInProcess();
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        RestaurantNotFoundException exception = assertThrows(
                RestaurantNotFoundException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Restaurant with id 1 was not found", exception.getMessage());
        verifyNoInteractions(dishPersistencePort);
    }

    @Test
    void shouldThrowDishNotFoundExceptionWhenDishDoesNotExist() {

        givenClientWithoutOrderInProcess();
        givenExistingRestaurant();
        when(dishPersistencePort.findById(FIRST_DISH_ID)).thenReturn(Optional.empty());

        DishNotFoundException exception = assertThrows(
                DishNotFoundException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Dish with id 10 was not found", exception.getMessage());
        verify(orderPersistencePort, never()).saveOrder(any(Order.class));
    }

    @Test
    void shouldRejectDishThatBelongsToAnotherRestaurant() {

        givenClientWithoutOrderInProcess();
        givenExistingRestaurant();
        when(dishPersistencePort.findById(FIRST_DISH_ID)).thenReturn(Optional.of(buildDish(FIRST_DISH_ID, RESTAURANT_ID, true)));
        when(dishPersistencePort.findById(SECOND_DISH_ID))
                .thenReturn(Optional.of(buildDish(SECOND_DISH_ID, OTHER_RESTAURANT_ID, true)));

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("All dishes must belong to the selected restaurant", exception.getMessage());
        verify(orderPersistencePort, never()).saveOrder(any(Order.class));
    }

    @Test
    void shouldRejectDisabledDish() {

        givenClientWithoutOrderInProcess();
        givenExistingRestaurant();
        when(dishPersistencePort.findById(FIRST_DISH_ID)).thenReturn(Optional.of(buildDish(FIRST_DISH_ID, RESTAURANT_ID, false)));

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Dish with id 10 is not available", exception.getMessage());
        verify(orderPersistencePort, never()).saveOrder(any(Order.class));
    }

    @Test
    void shouldRejectNullOrder() {

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(null)
        );

        assertEquals("Order data must not be null", exception.getMessage());
        verifyNoInteractions(orderPersistencePort, dishPersistencePort, restaurantPersistencePort, authenticatedUserPort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldRejectInvalidRestaurantId(Long invalidRestaurantId) {

        order.setRestaurantId(invalidRestaurantId);

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Restaurant id must be a positive number", exception.getMessage());
        verifyNoInteractions(orderPersistencePort, dishPersistencePort, restaurantPersistencePort, authenticatedUserPort);
    }

    @Test
    void shouldRejectOrderWithoutDishes() {

        order.setDishes(List.of());

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Order must contain at least one dish", exception.getMessage());
        verifyNoInteractions(orderPersistencePort, authenticatedUserPort);
    }

    @Test
    void shouldRejectOrderWithNullDishList() {

        order.setDishes(null);

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Order must contain at least one dish", exception.getMessage());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -3L})
    void shouldRejectInvalidDishId(Long invalidDishId) {

        order.setDishes(List.of(new OrderDish(invalidDishId, 1)));

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Dish id must be a positive number", exception.getMessage());
        verifyNoInteractions(orderPersistencePort, authenticatedUserPort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -2})
    void shouldRejectQuantityLowerThanOne(Integer invalidQuantity) {

        order.setDishes(List.of(new OrderDish(FIRST_DISH_ID, invalidQuantity)));

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Quantity must be greater than or equal to 1", exception.getMessage());
        verifyNoInteractions(orderPersistencePort, authenticatedUserPort);
    }

    @Test
    void shouldRejectSameDishTwiceInTheOrder() {

        order.setDishes(List.of(new OrderDish(FIRST_DISH_ID, 1), new OrderDish(FIRST_DISH_ID, 3)));

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Each dish can appear only once in the order", exception.getMessage());
        verifyNoInteractions(orderPersistencePort, authenticatedUserPort);
    }

    @Test
    void shouldRejectNullDishInsideTheOrder() {

        List<OrderDish> dishesWithNull = new ArrayList<>();
        dishesWithNull.add(null);
        order.setDishes(dishesWithNull);

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.createOrder(order)
        );

        assertEquals("Dish data must not be null", exception.getMessage());
    }

    @Test
    void shouldIgnoreClientIdStatusAndEmployeeSentByTheCaller() {

        order.setClientId(500L);
        order.setStatus(OrderStatus.DELIVERED);
        order.setEmployeeId(77L);
        givenClientWithoutOrderInProcess();
        givenExistingRestaurant();
        when(dishPersistencePort.findById(FIRST_DISH_ID)).thenReturn(Optional.of(buildDish(FIRST_DISH_ID, RESTAURANT_ID, true)));
        when(dishPersistencePort.findById(SECOND_DISH_ID)).thenReturn(Optional.of(buildDish(SECOND_DISH_ID, RESTAURANT_ID, true)));
        when(orderPersistencePort.saveOrder(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order createdOrder = orderUseCase.createOrder(order);

        assertEquals(CLIENT_ID, createdOrder.getClientId());
        assertEquals(OrderStatus.PENDING, createdOrder.getStatus());
        assertNull(createdOrder.getEmployeeId());
        assertFalse(createdOrder.getDishes().isEmpty());
    }

    @Test
    void shouldListOrdersOfTheEmployeeRestaurantFilteredByStatus() {

        PageResult<Order> expectedPage = new PageResult<>(List.of(new Order()), 0, 10, 1, 1);
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(EMPLOYEE_ID);
        when(restaurantEmployeePersistencePort.findByEmployeeId(EMPLOYEE_ID))
                .thenReturn(Optional.of(new RestaurantEmployee(RESTAURANT_ID, EMPLOYEE_ID)));
        when(orderPersistencePort.findByRestaurantAndStatus(RESTAURANT_ID, OrderStatus.PENDING, 0, 10))
                .thenReturn(expectedPage);

        PageResult<Order> actualPage = orderUseCase.findOrdersByStatus(OrderStatus.PENDING, 0, 10);

        assertSame(expectedPage, actualPage);
        verify(orderPersistencePort, times(1)).findByRestaurantAndStatus(RESTAURANT_ID, OrderStatus.PENDING, 0, 10);
    }

    @Test
    void shouldThrowEmployeeWithoutRestaurantExceptionWhenEmployeeIsNotAssigned() {

        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(EMPLOYEE_ID);
        when(restaurantEmployeePersistencePort.findByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.empty());

        EmployeeWithoutRestaurantException exception = assertThrows(
                EmployeeWithoutRestaurantException.class,
                () -> orderUseCase.findOrdersByStatus(OrderStatus.PENDING, 0, 10)
        );

        assertEquals("Employee is not assigned to any restaurant", exception.getMessage());
        verifyNoInteractions(orderPersistencePort);
    }

    @Test
    void shouldRejectListingWithoutStatus() {

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.findOrdersByStatus(null, 0, 10)
        );

        assertEquals("Order status is required", exception.getMessage());
        verifyNoInteractions(orderPersistencePort, restaurantEmployeePersistencePort, authenticatedUserPort);
    }

    @Test
    void shouldRejectListingWithInvalidPagination() {

        InvalidPaginationException exception = assertThrows(
                InvalidPaginationException.class,
                () -> orderUseCase.findOrdersByStatus(OrderStatus.READY, -1, 10)
        );

        assertEquals("Page number must be greater than or equal to 0", exception.getMessage());
        verifyNoInteractions(orderPersistencePort, restaurantEmployeePersistencePort, authenticatedUserPort);
    }

    @Test
    void shouldAssignPendingOrderToAuthenticatedEmployee() {

        givenEmployeeOfRestaurant();
        when(orderPersistencePort.findById(ORDER_ID))
                .thenReturn(Optional.of(buildStoredOrder(RESTAURANT_ID, OrderStatus.PENDING, null)));
        when(orderPersistencePort.updateOrder(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order assignedOrder = orderUseCase.assignOrder(ORDER_ID);

        assertEquals(EMPLOYEE_ID, assignedOrder.getEmployeeId());
        assertEquals(OrderStatus.IN_PREPARATION, assignedOrder.getStatus());
        verify(orderPersistencePort, times(1)).updateOrder(assignedOrder);
        verify(orderTracePort).registerStatusChange(assignedOrder, OrderStatus.PENDING);
    }

    @Test
    void shouldRejectAssigningOrderAlreadyTakenByAnotherEmployee() {

        givenEmployeeOfRestaurant();
        when(orderPersistencePort.findById(ORDER_ID))
                .thenReturn(Optional.of(buildStoredOrder(RESTAURANT_ID, OrderStatus.IN_PREPARATION, OTHER_EMPLOYEE_ID)));

        OrderNotPendingException exception = assertThrows(
                OrderNotPendingException.class,
                () -> orderUseCase.assignOrder(ORDER_ID)
        );

        assertEquals("Only pending orders can be assigned", exception.getMessage());
        verify(orderPersistencePort, never()).updateOrder(any(Order.class));
    }

    @Test
    void shouldRejectAssigningOrderOfAnotherRestaurant() {

        givenEmployeeOfRestaurant();
        when(orderPersistencePort.findById(ORDER_ID))
                .thenReturn(Optional.of(buildStoredOrder(OTHER_RESTAURANT_ID, OrderStatus.PENDING, null)));

        OrderFromAnotherRestaurantException exception = assertThrows(
                OrderFromAnotherRestaurantException.class,
                () -> orderUseCase.assignOrder(ORDER_ID)
        );

        assertEquals("Order belongs to another restaurant", exception.getMessage());
        verify(orderPersistencePort, never()).updateOrder(any(Order.class));
    }

    @Test
    void shouldThrowOrderNotFoundExceptionWhenAssigningMissingOrder() {

        givenEmployeeOfRestaurant();
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.empty());

        OrderNotFoundException exception = assertThrows(
                OrderNotFoundException.class,
                () -> orderUseCase.assignOrder(ORDER_ID)
        );

        assertEquals("Order with id 30 was not found", exception.getMessage());
        verify(orderPersistencePort, never()).updateOrder(any(Order.class));
    }

    @Test
    void shouldRejectAssigningWhenEmployeeHasNoRestaurant() {

        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(EMPLOYEE_ID);
        when(restaurantEmployeePersistencePort.findByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.empty());

        assertThrows(EmployeeWithoutRestaurantException.class, () -> orderUseCase.assignOrder(ORDER_ID));

        verifyNoInteractions(orderPersistencePort);
    }

    @Test
    void shouldRejectAssigningWithInvalidOrderId() {

        InvalidOrderDataException exception = assertThrows(
                InvalidOrderDataException.class,
                () -> orderUseCase.assignOrder(0L)
        );

        assertEquals("Order id must be a positive number", exception.getMessage());
        verifyNoInteractions(orderPersistencePort, restaurantEmployeePersistencePort, authenticatedUserPort);
    }

    @Test
    void shouldCancelOwnPendingOrder() {

        Order storedOrder = buildStoredOrder(RESTAURANT_ID, OrderStatus.PENDING, null);
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(CLIENT_ID);
        when(orderPersistencePort.updateOrder(storedOrder)).thenReturn(storedOrder);

        Order cancelledOrder = orderUseCase.cancelOrder(ORDER_ID);

        assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());
        verify(orderPersistencePort).updateOrder(storedOrder);
        verify(orderTracePort).registerStatusChange(storedOrder, OrderStatus.PENDING);
    }

    @Test
    void shouldRejectCancellingOrderOfAnotherClient() {

        Order storedOrder = buildStoredOrder(RESTAURANT_ID, OrderStatus.PENDING, null);
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OTHER_CLIENT_ID);

        NotOrderClientException exception = assertThrows(
                NotOrderClientException.class,
                () -> orderUseCase.cancelOrder(ORDER_ID)
        );

        assertEquals("Only the client who placed the order can cancel it", exception.getMessage());
        verify(orderPersistencePort, never()).updateOrder(any(Order.class));
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = "PENDING", mode = EnumSource.Mode.EXCLUDE)
    void shouldRejectCancellingOrderThatIsNotPending(OrderStatus status) {

        Order storedOrder = buildStoredOrder(RESTAURANT_ID, status, EMPLOYEE_ID);
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(CLIENT_ID);

        OrderNotCancellableException exception = assertThrows(
                OrderNotCancellableException.class,
                () -> orderUseCase.cancelOrder(ORDER_ID)
        );

        assertEquals("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse", exception.getMessage());
        verify(orderPersistencePort, never()).updateOrder(any(Order.class));
        verifyNoInteractions(orderTracePort);
    }

    @Test
    void shouldThrowOrderNotFoundExceptionWhenCancellingMissingOrder() {

        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderUseCase.cancelOrder(ORDER_ID));

        verify(orderPersistencePort, never()).updateOrder(any(Order.class));
    }

    private void givenEmployeeOfRestaurant() {

        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(EMPLOYEE_ID);
        when(restaurantEmployeePersistencePort.findByEmployeeId(EMPLOYEE_ID))
                .thenReturn(Optional.of(new RestaurantEmployee(RESTAURANT_ID, EMPLOYEE_ID)));
    }

    private Order buildStoredOrder(Long restaurantId, OrderStatus status, Long employeeId) {

        Order storedOrder = new Order();
        storedOrder.setId(ORDER_ID);
        storedOrder.setClientId(CLIENT_ID);
        storedOrder.setRestaurantId(restaurantId);
        storedOrder.setStatus(status);
        storedOrder.setEmployeeId(employeeId);
        return storedOrder;
    }

    private void givenClientWithoutOrderInProcess() {

        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(CLIENT_ID);
        when(orderPersistencePort.existsByClientIdAndStatusIn(CLIENT_ID, OrderStatus.inProcessStatuses()))
                .thenReturn(false);
    }

    private void givenExistingRestaurant() {

        Restaurant restaurant = new Restaurant();
        restaurant.setId(RESTAURANT_ID);
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    private Dish buildDish(Long dishId, Long restaurantId, boolean active) {

        Dish dish = new Dish();
        dish.setId(dishId);
        dish.setRestaurantId(restaurantId);
        dish.setActive(active);
        return dish;
    }
}
package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderDish;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.DishEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.OrderDishEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.OrderEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.IOrderEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IDishRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IOrderRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderJpaAdapterTest {

    private static final Long RESTAURANT_ID = 1L;
    private static final Long CLIENT_ID = 9L;
    private static final Long DISH_ID = 10L;
    private static final Long ORDER_ID = 30L;
    private static final Long EMPLOYEE_ID = 20L;

    @Mock
    private IOrderRepository orderRepository;

    @Mock
    private IRestaurantRepository restaurantRepository;

    @Mock
    private IDishRepository dishRepository;

    @Mock
    private IOrderEntityMapper orderEntityMapper;

    @InjectMocks
    private OrderJpaAdapter orderJpaAdapter;

    private Order order;

    @BeforeEach
    void setUp() {

        order = new Order();
        order.setRestaurantId(RESTAURANT_ID);
        order.setClientId(CLIENT_ID);
        order.setStatus(OrderStatus.PENDING);
        order.setDishes(List.of(new OrderDish(DISH_ID, 3)));
    }

    @Test
    void shouldSaveOrderWithItsRestaurantAndDishes() {

        RestaurantEntity restaurantEntity = new RestaurantEntity();
        restaurantEntity.setId(RESTAURANT_ID);
        DishEntity dishReference = new DishEntity();
        dishReference.setId(DISH_ID);
        OrderEntity savedEntity = new OrderEntity();
        Order expectedOrder = new Order();
        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurantEntity));
        when(orderEntityMapper.toEntity(order)).thenReturn(new OrderEntity());
        when(dishRepository.getReferenceById(DISH_ID)).thenReturn(dishReference);
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(savedEntity);
        when(orderEntityMapper.toOrder(savedEntity)).thenReturn(expectedOrder);

        Order result = orderJpaAdapter.saveOrder(order);

        ArgumentCaptor<OrderEntity> captor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderRepository, times(1)).save(captor.capture());
        OrderEntity entityToSave = captor.getValue();
        assertSame(restaurantEntity, entityToSave.getRestaurant());
        assertEquals(1, entityToSave.getDishes().size());
        OrderDishEntity orderDishEntity = entityToSave.getDishes().getFirst();
        assertSame(entityToSave, orderDishEntity.getOrder());
        assertSame(dishReference, orderDishEntity.getDish());
        assertEquals(3, orderDishEntity.getQuantity());
        assertSame(expectedOrder, result);
    }

    @Test
    void shouldThrowRestaurantNotFoundExceptionWhenRestaurantDisappearedBeforeSaving() {

        when(restaurantRepository.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        RestaurantNotFoundException exception = assertThrows(
                RestaurantNotFoundException.class,
                () -> orderJpaAdapter.saveOrder(order)
        );

        assertEquals("Restaurant with id 1 was not found", exception.getMessage());
        verify(orderRepository, never()).save(any(OrderEntity.class));
    }

    @Test
    void shouldReturnPageOfOrdersOfARestaurantByStatus() {

        OrderEntity orderEntity = new OrderEntity();
        Order mappedOrder = new Order();
        PageRequest pageRequest = PageRequest.of(1, 5);
        when(orderRepository.findAllByRestaurantIdAndStatusOrderByDateAsc(RESTAURANT_ID, OrderStatus.PENDING, pageRequest))
                .thenReturn(new PageImpl<>(List.of(orderEntity), pageRequest, 6));
        when(orderEntityMapper.toOrder(orderEntity)).thenReturn(mappedOrder);

        PageResult<Order> result = orderJpaAdapter.findByRestaurantAndStatus(RESTAURANT_ID, OrderStatus.PENDING, 1, 5);

        assertSame(mappedOrder, result.getContent().getFirst());
        assertEquals(1, result.getPageNumber());
        assertEquals(5, result.getPageSize());
        assertEquals(6, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
    }

    @Test
    void shouldFindOrderByIdAndMapItToDomain() {

        OrderEntity orderEntity = new OrderEntity();
        Order mappedOrder = new Order();
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderEntity));
        when(orderEntityMapper.toOrder(orderEntity)).thenReturn(mappedOrder);

        assertSame(mappedOrder, orderJpaAdapter.findById(ORDER_ID).orElseThrow());
    }

    @Test
    void shouldReturnEmptyWhenOrderDoesNotExist() {

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertTrue(orderJpaAdapter.findById(ORDER_ID).isEmpty());
    }

    @Test
    void shouldUpdateOnlyStatusEmployeeAndPinOfTheStoredOrder() {

        OrderEntity storedEntity = new OrderEntity();
        storedEntity.setId(ORDER_ID);
        storedEntity.setClientId(CLIENT_ID);
        storedEntity.setStatus(OrderStatus.PENDING);
        Order orderToUpdate = new Order();
        orderToUpdate.setId(ORDER_ID);
        orderToUpdate.setStatus(OrderStatus.IN_PREPARATION);
        orderToUpdate.setEmployeeId(EMPLOYEE_ID);
        orderToUpdate.setPin("012345");
        Order mappedOrder = new Order();
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedEntity));
        when(orderRepository.save(storedEntity)).thenReturn(storedEntity);
        when(orderEntityMapper.toOrder(storedEntity)).thenReturn(mappedOrder);

        Order result = orderJpaAdapter.updateOrder(orderToUpdate);

        assertSame(mappedOrder, result);
        assertEquals(OrderStatus.IN_PREPARATION, storedEntity.getStatus());
        assertEquals(EMPLOYEE_ID, storedEntity.getEmployeeId());
        assertEquals("012345", storedEntity.getPin());
        assertEquals(CLIENT_ID, storedEntity.getClientId());
        verify(orderRepository, times(1)).save(storedEntity);
    }

    @Test
    void shouldThrowOrderNotFoundExceptionWhenUpdatingMissingOrder() {

        Order orderToUpdate = new Order();
        orderToUpdate.setId(ORDER_ID);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        OrderNotFoundException exception = assertThrows(
                OrderNotFoundException.class,
                () -> orderJpaAdapter.updateOrder(orderToUpdate)
        );

        assertEquals("Order with id 30 was not found", exception.getMessage());
        verify(orderRepository, never()).save(any(OrderEntity.class));
    }

    @Test
    void shouldDelegateInProcessOrderCheckToRepository() {

        List<OrderStatus> statuses = OrderStatus.inProcessStatuses();
        when(orderRepository.existsByClientIdAndStatusIn(CLIENT_ID, statuses)).thenReturn(true);

        boolean result = orderJpaAdapter.existsByClientIdAndStatusIn(CLIENT_ID, statuses);

        assertTrue(result);
        verify(orderRepository, times(1)).existsByClientIdAndStatusIn(CLIENT_ID, statuses);
    }
}
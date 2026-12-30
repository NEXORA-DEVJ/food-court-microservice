package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.foodcourt.domain.model.Order;
import com.pragma.foodcourt.domain.model.OrderDish;
import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.domain.model.PageResult;
import com.pragma.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.foodcourt.domain.util.DomainMessages;
import com.pragma.foodcourt.domain.util.ResourceName;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.OrderDishEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.OrderEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.RestaurantEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.IOrderEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IDishRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IOrderRepository;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderJpaAdapter implements IOrderPersistencePort {

    private final IOrderRepository orderRepository;
    private final IRestaurantRepository restaurantRepository;
    private final IDishRepository dishRepository;
    private final IOrderEntityMapper orderEntityMapper;

    @Override
    public Order saveOrder(Order order) {

        RestaurantEntity restaurantEntity = restaurantRepository.findById(order.getRestaurantId())
                .orElseThrow(() -> new RestaurantNotFoundException(
                        DomainMessages.notFoundById(ResourceName.RESTAURANT, order.getRestaurantId())));

        OrderEntity orderEntity = orderEntityMapper.toEntity(order);
        orderEntity.setRestaurant(restaurantEntity);
        order.getDishes().forEach(orderDish -> orderEntity.getDishes().add(toOrderDishEntity(orderEntity, orderDish)));

        OrderEntity savedEntity = orderRepository.save(orderEntity);
        return orderEntityMapper.toOrder(savedEntity);
    }

    @Override
    public Optional<Order> findById(Long id) {

        return orderRepository.findById(id).map(orderEntityMapper::toOrder);
    }

    @Override
    public Order updateOrder(Order order) {

        OrderEntity orderEntity = orderRepository.findById(order.getId())
                .orElseThrow(() -> new OrderNotFoundException(
                        DomainMessages.notFoundById(ResourceName.ORDER, order.getId())));

        orderEntity.setStatus(order.getStatus());
        orderEntity.setEmployeeId(order.getEmployeeId());
        orderEntity.setPin(order.getPin());

        OrderEntity savedEntity = orderRepository.save(orderEntity);
        return orderEntityMapper.toOrder(savedEntity);
    }

    @Override
    public boolean existsByClientIdAndStatusIn(Long clientId, List<OrderStatus> statuses) {

        return orderRepository.existsByClientIdAndStatusIn(clientId, statuses);
    }

    @Override
    public PageResult<Order> findByRestaurantAndStatus(Long restaurantId, OrderStatus status, int pageNumber, int pageSize) {

        Page<OrderEntity> orderPage = orderRepository.findAllByRestaurantIdAndStatusOrderByDateAsc(
                restaurantId,
                status,
                PageRequest.of(pageNumber, pageSize)
        );

        return new PageResult<>(
                orderPage.getContent().stream().map(orderEntityMapper::toOrder).toList(),
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements(),
                orderPage.getTotalPages()
        );
    }

    private OrderDishEntity toOrderDishEntity(OrderEntity orderEntity, OrderDish orderDish) {

        OrderDishEntity orderDishEntity = new OrderDishEntity();
        orderDishEntity.setOrder(orderEntity);
        orderDishEntity.setDish(dishRepository.getReferenceById(orderDish.getDishId()));
        orderDishEntity.setQuantity(orderDish.getQuantity());
        return orderDishEntity;
    }
}
package com.pragma.foodcourt.infrastructure.output.jpa.repository;

import com.pragma.foodcourt.domain.model.OrderStatus;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IOrderRepository extends JpaRepository<OrderEntity, Long> {

    boolean existsByClientIdAndStatusIn(Long clientId, List<OrderStatus> statuses);

    Page<OrderEntity> findAllByRestaurantIdAndStatusOrderByDateAsc(Long restaurantId, OrderStatus status, Pageable pageable);
}
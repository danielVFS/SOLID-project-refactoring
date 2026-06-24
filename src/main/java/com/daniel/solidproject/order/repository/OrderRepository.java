package com.daniel.solidproject.order.repository;

import com.daniel.solidproject.order.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
}

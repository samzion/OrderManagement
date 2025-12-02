package com.samson.orderManagement.OrderManagement.repositories;

import com.samson.orderManagement.OrderManagement.models.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

}

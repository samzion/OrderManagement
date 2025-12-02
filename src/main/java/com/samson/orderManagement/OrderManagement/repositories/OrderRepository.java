package com.samson.orderManagement.OrderManagement.repositories;

import com.samson.orderManagement.OrderManagement.models.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository  extends JpaRepository<Order, Long> {
}

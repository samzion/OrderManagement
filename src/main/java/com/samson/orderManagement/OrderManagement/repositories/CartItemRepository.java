package com.samson.orderManagement.OrderManagement.repositories;

import com.samson.orderManagement.OrderManagement.models.entities.Cart;
import com.samson.orderManagement.OrderManagement.models.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Integer> {


    List<CartItem> findByCartId(Integer cartId);
    Optional<CartItem> findByCartIdAndStatus(Integer cartId, String status);
    Optional<CartItem> findByCartIdAndProductId(Integer cartId, Integer productId);
}

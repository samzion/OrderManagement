package com.samson.orderManagement.OrderManagement.models.dtos;

import com.samson.orderManagement.OrderManagement.models.entities.Cart;
import com.samson.orderManagement.OrderManagement.models.entities.CartItem;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CartItemDto {

    private Integer id;
    private Integer cartId;
    private Integer productId;
    private Integer quantity;
    private double priceAtAdd;
    private String status;
    private Cart cart;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;

    public CartItemDto(CartItem cartItem) {
        this.id = cartItem.getId();
        this.cartId=cartItem.getCartId();
        this.productId=cartItem.getProductId();
        this.quantity=cartItem.getQuantity();
        this.priceAtAdd=cartItem.getPriceAtAdd();
        this.status=cartItem.getStatus();
    }
}

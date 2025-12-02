package com.samson.orderManagement.OrderManagement.models.responses;

import com.samson.orderManagement.OrderManagement.models.dtos.CartItemDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CartItemResponse {
    private String message;
    private CartItemDto cartItemDto;
}

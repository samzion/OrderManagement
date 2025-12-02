package com.samson.orderManagement.OrderManagement.controllers;

import com.samson.orderManagement.OrderManagement.models.dtos.LoggedInUserDetails;
import com.samson.orderManagement.OrderManagement.models.requests.AddItemToCartRequest;
import com.samson.orderManagement.OrderManagement.models.requests.CheckOutRequest;
import com.samson.orderManagement.OrderManagement.models.responses.CartItemResponse;
import com.samson.orderManagement.OrderManagement.models.responses.PaymentResponse;
import com.samson.orderManagement.OrderManagement.services.CartItemService;
import com.samson.orderManagement.OrderManagement.services.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CartItemService cartItemService;

    @PostMapping("/add-item")
    public ResponseEntity<?> addItemToCart(
            @AuthenticationPrincipal LoggedInUserDetails userDetails,
            @RequestBody @Valid AddItemToCartRequest request){
        System.out.println("Inside addItemToCart controller");
        CartItemResponse cartItemResponse = cartService.addToCart(userDetails, request);
        if(cartItemResponse.getCartItemDto()==null){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(cartItemResponse.getMessage());
        }
        return ResponseEntity.ok(cartItemResponse);
    }

    @PostMapping("/check-out")
    public ResponseEntity<?> checkOut( @AuthenticationPrincipal LoggedInUserDetails userDetails,
                                       @RequestBody @Valid CheckOutRequest request) throws Exception {
        System.out.println("Inside Checkout controller");
        PaymentResponse response = cartService.checkOut(userDetails, request);
        return ResponseEntity.ok(response);
    }
}

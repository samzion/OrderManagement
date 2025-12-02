package com.samson.orderManagement.OrderManagement.services;


import com.samson.orderManagement.OrderManagement.models.dtos.CartItemDto;
import com.samson.orderManagement.OrderManagement.models.entities.Cart;
import com.samson.orderManagement.OrderManagement.models.entities.CartItem;
import com.samson.orderManagement.OrderManagement.models.entities.Product;
import com.samson.orderManagement.OrderManagement.models.requests.AddItemToCartRequest;
import com.samson.orderManagement.OrderManagement.models.responses.CartItemResponse;
import com.samson.orderManagement.OrderManagement.repositories.CartItemRepository;
import com.samson.orderManagement.OrderManagement.repositories.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartItemService {
    private final CartItemRepository cartItemRepository;

    public CartItemResponse createCartItem(AddItemToCartRequest request, Cart cart, Product product){

        CartItemResponse cartItemResponse =  new CartItemResponse();
        //cartItem is exist before in an active cart?  check
        Optional<CartItem> existingCartItem =  cartItemRepository.findByCartIdAndProductId(cart.getId(), request.getProductId());
        CartItemDto cartItemDto = new CartItemDto();
        if(existingCartItem.isPresent()){
            cartItemDto = new CartItemDto(existingCartItem.get());
            if(cartItemDto.getQuantity() + request.getQuantity() > product.getStock()){
                cartItemResponse.setMessage("Insufficient stock");
                cartItemResponse.setCartItemDto(null);
                return cartItemResponse;
            }
            CartItem toBeSavedCartItem = existingCartItem.get();
            toBeSavedCartItem.setQuantity(toBeSavedCartItem.getQuantity()+ request.getQuantity());
            toBeSavedCartItem.setUpdatedOn(LocalDateTime.now());
            CartItem savedCartItem =  cartItemRepository.save(toBeSavedCartItem);
            cartItemResponse.setCartItemDto(new CartItemDto(savedCartItem));
        } else{

            CartItem toBeSavedCartItem = new CartItem();
            toBeSavedCartItem.setCartId(cart.getId());
            toBeSavedCartItem.setCart(cart);
            toBeSavedCartItem.setStatus("OPEN");
            toBeSavedCartItem.setProductId(product.getId());
            toBeSavedCartItem.setPriceAtAdd(product.getPrice());
            toBeSavedCartItem.setQuantity(request.getQuantity());
            toBeSavedCartItem.setCreatedOn(LocalDateTime.now());
            toBeSavedCartItem.setUpdatedOn(LocalDateTime.now());
            CartItem savedCartItem =  cartItemRepository.save(toBeSavedCartItem);
            cartItemResponse.setCartItemDto(new CartItemDto(savedCartItem));
        }

        cartItemResponse.setMessage("Cart Item with id " + cartItemResponse.getCartItemDto().getId() + " has been added to cart " + cart.getId());
        return cartItemResponse;
    }
//
//    public Optional<CartItem> getCartItem(Integer Id){
//        return
//    }

}

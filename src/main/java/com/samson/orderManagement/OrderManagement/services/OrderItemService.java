package com.samson.orderManagement.OrderManagement.services;

import com.samson.orderManagement.OrderManagement.models.entities.Order;
import com.samson.orderManagement.OrderManagement.models.entities.OrderItem;
import com.samson.orderManagement.OrderManagement.models.entities.Product;
import com.samson.orderManagement.OrderManagement.models.requests.PayForItemRequest;
import com.samson.orderManagement.OrderManagement.repositories.OrderItemRepository;
import com.samson.orderManagement.OrderManagement.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderItemService {
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public OrderItem addOrderItem(Order order, PayForItemRequest payForItemRequest){
        OrderItem orderItem = new OrderItem();
        Product product = productRepository.findById(payForItemRequest.getProductId()).get();
        orderItem.setProductId(product.getId());
        orderItem.setOrderId(order.getId());
        orderItem.setPrice(product.getPrice());
        orderItem.setQuantity(payForItemRequest.getQuantity());
        return orderItemRepository.save(orderItem);
    }

}

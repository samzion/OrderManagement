package com.samson.orderManagement.OrderManagement.services;

import com.samson.orderManagement.OrderManagement.clients.PaymentRestClient;
import com.samson.orderManagement.OrderManagement.exceptions.ResourceNotFoundException;
import com.samson.orderManagement.OrderManagement.models.dtos.LoggedInUserDetails;
import com.samson.orderManagement.OrderManagement.models.entities.Order;
import com.samson.orderManagement.OrderManagement.models.entities.OrderItem;
import com.samson.orderManagement.OrderManagement.models.entities.Product;
import com.samson.orderManagement.OrderManagement.models.requests.MerchantPayment;
import com.samson.orderManagement.OrderManagement.models.requests.PayForItemRequest;
import com.samson.orderManagement.OrderManagement.models.requests.PaymentRequest;
import com.samson.orderManagement.OrderManagement.models.responses.PaymentResponse;
import com.samson.orderManagement.OrderManagement.repositories.OrderItemRepository;
import com.samson.orderManagement.OrderManagement.repositories.OrderRepository;
import com.samson.orderManagement.OrderManagement.repositories.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderItemService orderItemService;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRestClient paymentRestClient;

    public Order createOrder(Integer userId){
        Order order = new Order();
        order.setUserId(userId);
        return orderRepository.save(order);
    }

    public PaymentResponse payForAnItem(LoggedInUserDetails userDetails, @Valid PayForItemRequest payRequest) throws Exception {

        Integer userId = userDetails.getId();
        int productId = payRequest.getProductId();
        int quantityRequested = payRequest.getQuantity();

        Optional<Product> productOptional = productRepository.findById(payRequest.getProductId());
        if (productOptional.isEmpty()) {
            throw new ResourceNotFoundException("Product id does not exist");
        }
        Product product = productOptional.get();
        if (product.getStock() < quantityRequested) {
            throw new Exception("Insufficient Stock");
        }
        //TODO: Avoid to the bearest minimum database call
        Order order = this.createOrder(userId);
        OrderItem orderItem = orderItemService.addOrderItem(order, payRequest);

        //prepare pay load for payment
        List<MerchantPayment> merchantPayments = new ArrayList<>();
        MerchantPayment merchantPayment = new MerchantPayment();
        merchantPayment.setMerchantId(product.getMerchantId());
        merchantPayment.setAmount(product.getPrice() * quantityRequested);
        merchantPayments.add(merchantPayment);
        double totalAmount = 0;
        for (MerchantPayment merchantPayment1 : merchantPayments) {
            totalAmount += merchantPayment1.getAmount();
        }
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setTotalAmount(totalAmount);
        paymentRequest.setMerchantPayments(merchantPayments);
        paymentRequest.setPayLater(payRequest.isPayLater());
        paymentRequest.setOrderId(order.getId());

        //call payment service client
        PaymentResponse paymentResponse = paymentRestClient.createPayment(paymentRequest);
        if (paymentResponse.getStatus() == null || !(paymentResponse.getStatus() == 200)) {
            throw new Exception("Payment unsuccessful!!!");
        }
        //update orderItem status to confirmed
        order.setTransactionId(paymentResponse.getTransactionId());
        orderItem.setStatus("CONFIRMED");
        orderRepository.save(order);
        orderItemRepository.save(orderItem);
        product.setStock(product.getStock() - quantityRequested);
        productRepository.save(product);

        return paymentResponse;
    }


}

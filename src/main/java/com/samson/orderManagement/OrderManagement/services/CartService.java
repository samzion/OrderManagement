package com.samson.orderManagement.OrderManagement.services;

import com.samson.orderManagement.OrderManagement.clients.PaymentRestClient;
import com.samson.orderManagement.OrderManagement.exceptions.ResourceNotFoundException;
import com.samson.orderManagement.OrderManagement.models.dtos.CartDto;
import com.samson.orderManagement.OrderManagement.models.dtos.LoggedInUserDetails;
import com.samson.orderManagement.OrderManagement.models.entities.*;
import com.samson.orderManagement.OrderManagement.models.requests.AddItemToCartRequest;
import com.samson.orderManagement.OrderManagement.models.requests.CheckOutRequest;
import com.samson.orderManagement.OrderManagement.models.requests.MerchantPayment;
import com.samson.orderManagement.OrderManagement.models.requests.PaymentRequest;
import com.samson.orderManagement.OrderManagement.models.responses.CartItemResponse;
import com.samson.orderManagement.OrderManagement.models.responses.PaymentResponse;
import com.samson.orderManagement.OrderManagement.repositories.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Spliterator;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;
    private final CartItemService cartItemService;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRestClient paymentRestClient;

    public  Optional<Cart> createCart(Integer userId){
        Cart cart = new Cart();
        cart.setUserId(userId);
        return Optional.of(cartRepository.save(cart));
    }

    public ResponseEntity<?> getCartDetails(Integer userId){
        List<Cart> carts = cartRepository.findByUserId(userId);

        return ResponseEntity.ok(carts);
    }

    public Optional<Cart> getActiveCartDetails(Integer userId){
        return cartRepository.findByUserIdAndStatus(userId, "OPEN");

    }

    public CartItemResponse addToCart(LoggedInUserDetails userDetails, AddItemToCartRequest request){

        //check whether product exist and stock is sufficient
        Optional<Product> product = productService.findProduct(request.getProductId());
        if(product.isEmpty()){
            return new CartItemResponse("Product id " + request.getProductId() + " does not exist", null);
        }
        if( request.getQuantity()<= product.get().getStock()){
            //check  whether user ha    s active cart
            Optional<Cart> activeCart = cartRepository.findByUserIdAndStatus(userDetails.getId(),"OPEN");
            //if no active cart, create one
            if(activeCart.isEmpty()){
                activeCart = createCart(userDetails.getId());
            }
            return cartItemService.createCartItem(request, activeCart.get(), product.get());
        }

        return new CartItemResponse("Insufficient stock", null);
    }


    public PaymentResponse checkOut(LoggedInUserDetails userDetails, @Valid CheckOutRequest request) throws Exception {
        //1. check if userId in authorization matches userId field in carts table.
        Optional<Cart> cartOptional = cartRepository.findById(request.getCartId());
        if (cartOptional.isEmpty()) {
            throw new ResourceNotFoundException("Invalid cart id");
        }
        Cart cart = cartOptional.get();
        if (userDetails.getId() != cart.getId()) {
            throw new Exception("Unauthorized! user id mismatch.");
        }
        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        cart.setStatus("CHECKEDOUT");
        Order order = new Order();
        order.setUserId(cart.getUserId());
        cartRepository.save(cart);
        Order savedOrder = orderRepository.save(order);
        List<OrderItem> orderItems = new ArrayList<>();
        List<MerchantPayment> merchantPayments = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Optional<Product> productOptional = productRepository.findById(cartItem.getProductId());
            if (productOptional.isEmpty()) {
                throw new Exception("Unknown error. Cannot find product.");
            }

            Product product = productOptional.get();
            if (cartItem.getQuantity() > product.getStock()) {
                throw new Exception("Insufficient stock");
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(product.getId());
            orderItem.setPrice(product.getPrice());
            OrderItem savedOrderItem = orderItemRepository.save(orderItem);
            MerchantPayment merchantPayment = new MerchantPayment();
            merchantPayment.setMerchantId(product.getMerchantId());
            merchantPayment.setAmount(savedOrderItem.getTotalAmount());
            merchantPayments.add(merchantPayment);
            orderItems.add(orderItem);
        }
        double totalAmount = 0;
        for (MerchantPayment merchantPayment : merchantPayments) {
            totalAmount += merchantPayment.getAmount();
        }
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setTotalAmount(totalAmount);
        paymentRequest.setMerchantPayments(merchantPayments);
        paymentRequest.setPayLater(request.isPayLater());
        paymentRequest.setOrderId(order.getId());

        //call payment service client
        PaymentResponse paymentResponse = paymentRestClient.createPayment(paymentRequest);
        if (paymentResponse.getStatus() == null || !(paymentResponse.getStatus() == 200)) {
            throw new Exception("Payment failure!!!");
        }
        //update order status to "CONFIRMED"
        order.setTransactionId(paymentResponse.getTransactionId());
        order.setStatus("CONFIRMED");
        orderRepository.save(order);
        for (OrderItem orderItem : orderItems) {
            Product product = new Product();
            Optional<Product> productOptional = productRepository.findById(orderItem.getProductId());
            product = productOptional.get();
            if (orderItem.getQuantity() > product.getStock()) {
                throw new Exception("Insufficient stock");
            }
            product.setStock(product.getStock() - orderItem.getQuantity());
            productRepository.save(product);
        }
        return paymentResponse;
        //2. find product by product Id to get current price of product
        //3. update price field of order item with price from products table
        //4. create the order with status pending
        //5. then add all items in cart to order. convert each CartItem to orderItem
        //6. Get list of orderItems with the created order id.
        //7. For each orderItem
        //find product by productId and fetch merchantId Assign tp payload variable
        //assign total field to each MerchantPayment"s subtotal properties
        //assign orderId to payLoad
        //Call RestClient to build payload and call payment Service and receive response
        //if response is 200,update the orderId and status to Confirmed and transaction field.
        //return response to controller
    }

}

package com.samson.orderManagement.OrderManagement.controllers;

import com.samson.orderManagement.OrderManagement.models.dtos.LoggedInUserDetails;
import com.samson.orderManagement.OrderManagement.models.dtos.ProductFilter;
import com.samson.orderManagement.OrderManagement.models.entities.Product;
import com.samson.orderManagement.OrderManagement.models.requests.InsertProductRequest;
import com.samson.orderManagement.OrderManagement.models.requests.PayForItemRequest;
import com.samson.orderManagement.OrderManagement.models.requests.UpdateProductStockRequest;
import com.samson.orderManagement.OrderManagement.models.responses.PaymentResponse;
import com.samson.orderManagement.OrderManagement.models.responses.ProductResponse;
import com.samson.orderManagement.OrderManagement.responses.ProductResponseMessage;
import com.samson.orderManagement.OrderManagement.services.OrderService;
import com.samson.orderManagement.OrderManagement.services.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final OrderService orderService;

    @PostMapping("/create")
    public ResponseEntity<?> createProduct(
            @AuthenticationPrincipal LoggedInUserDetails user,
            @RequestBody @Valid InsertProductRequest request) {
        System.out.println("Inside createProduct controller");

        if (!"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only merchants can create products.");
        }

        ProductResponse product = productService.createProduct(request, user.getMerchant().getId());
        return ResponseEntity.ok(product);
    }

    @PostMapping("/update-stock")
    public ResponseEntity<?> updateStock(
            @AuthenticationPrincipal LoggedInUserDetails user,
            @Valid @RequestBody  UpdateProductStockRequest request){
        System.out.println("Inside updateStock controller");

        if (!"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only merchants can update stock.");
        }

        ProductResponseMessage productResponseMessage = productService.updateProduct(user, request);

        if (productResponseMessage.getMessage().equalsIgnoreCase("Stock updated successfully!!!")){
            return ResponseEntity.ok(productResponseMessage);
        } else{
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(productResponseMessage.getMessage());
        }

    }

    @GetMapping("/fetch")
    public ResponseEntity<?> getProducts(@ModelAttribute ProductFilter filter) {
        List<Product> products = productService.findProductsByFilter(filter);
        return ResponseEntity.ok(products);
    }

    @PostMapping("/pay")
    public ResponseEntity<?> payForOneProduct(@AuthenticationPrincipal LoggedInUserDetails userDetails,
                                              @RequestBody @Valid PayForItemRequest payRequest) throws Exception {
        System.out.println("Inside pay controller");
        PaymentResponse response = orderService.payForAnItem(userDetails, payRequest);

        return ResponseEntity.ok(response);
    }


}

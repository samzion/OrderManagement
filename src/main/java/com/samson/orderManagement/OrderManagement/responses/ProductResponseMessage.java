package com.samson.orderManagement.OrderManagement.responses;

import com.samson.orderManagement.OrderManagement.models.responses.ProductResponse;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProductResponseMessage{
    private String message;
    private ProductResponse productResponse;

    public ProductResponseMessage(ProductResponse productResponse){
        this.productResponse = productResponse;
    }
}

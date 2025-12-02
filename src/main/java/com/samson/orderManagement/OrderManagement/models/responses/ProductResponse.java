package com.samson.orderManagement.OrderManagement.models.responses;

import com.samson.orderManagement.OrderManagement.models.entities.Product;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private int id;
    private int merchantId;
    private String name;
    private String category;
    private double price;
    private int stock;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;

    public ProductResponse(Product product){
        this.id= product.getId();
        this.merchantId= product.getMerchantId();
        this.name= product.getName();
        this.category= product.getCategory();
        this.price= product.getPrice();
        this.stock= product.getStock();
    }
}

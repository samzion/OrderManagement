package com.samson.orderManagement.OrderManagement.models.dtos;

import com.samson.orderManagement.OrderManagement.models.requests.InsertProductRequest;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Setter
@Getter
public class ProductDto {


    public ProductDto(InsertProductRequest request) {
        this.name = request.getName();
        this.category = request.getCategory();
        this.price=request.getPrice();
        this.stock= request.getStock();
    }

    private Integer id;
    private Integer merchantId;
    private String name;
    private String category;
    private double price;
    private Integer stock;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
}

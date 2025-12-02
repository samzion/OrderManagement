package com.samson.orderManagement.OrderManagement.models.dtos;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class ProductFilter {
    private String category;
    private String name;
    private Double minPrice;
    private Double maxPrice;
    private Integer minStock;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate createdAfter;
}

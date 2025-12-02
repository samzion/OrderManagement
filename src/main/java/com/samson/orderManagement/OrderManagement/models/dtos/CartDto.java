package com.samson.orderManagement.OrderManagement.models.dtos;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Setter
@Getter
public class CartDto {
    private Integer id;
    private Integer userId;
    private String status ;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
}

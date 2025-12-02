package com.samson.orderManagement.OrderManagement.models.responses;

import lombok.Data;

@Data
public class MerchantResponse {
    private Integer id;
    private String name;
    private String address;
    private String phone;
}

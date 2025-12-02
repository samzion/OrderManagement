package com.samson.orderManagement.OrderManagement.models.responses;

import lombok.Data;

@Data
public class UserResponse {
    private Integer id;
    private String firstname;
    private String lastname;
    private String email;
    private String address;
    private String role;
    private String gender;
    private MerchantResponse merchant;
}

package com.samson.orderManagement.OrderManagement.models.dtos;

import lombok.Data;

@Data
public class LoggedInUserDetails {
    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private String address;
    private String gender;
    private String role;

    private MerchantDto merchant;
}

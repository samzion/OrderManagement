package com.samson.orderManagement.OrderManagement.models.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MerchantDto {

    private Integer id;

    private Integer userId;


    private String  businessName;


    private String businessAddress;


    private String phoneNumber;

}

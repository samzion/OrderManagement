package com.samson.orderManagement.OrderManagement.models.requests;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
public class MerchantPayment {
    private Integer merchantId;
    private double amount;
}

package com.samson.orderManagement.OrderManagement.models.responses;

import lombok.*;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponse {
    private Integer status;
    private String message;
    private  Long transactionId;
}
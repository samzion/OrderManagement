package com.samson.orderManagement.OrderManagement.models.requests;





import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Data
@Setter
@Getter
public class PaymentRequest {
    private Integer orderId;
    private double totalAmount;
    private List<MerchantPayment> merchantPayments;
    private boolean payLater;
}

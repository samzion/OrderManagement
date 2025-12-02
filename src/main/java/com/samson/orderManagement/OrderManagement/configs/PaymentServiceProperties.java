package com.samson.orderManagement.OrderManagement.configs;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "payment.service")
public class PaymentServiceProperties {
    private String baseUrl;
}

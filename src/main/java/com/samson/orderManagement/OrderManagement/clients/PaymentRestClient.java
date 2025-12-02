package com.samson.orderManagement.OrderManagement.clients;

import com.samson.orderManagement.OrderManagement.configs.PaymentServiceProperties;
import com.samson.orderManagement.OrderManagement.models.requests.PaymentRequest;
import com.samson.orderManagement.OrderManagement.models.responses.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;


@RequiredArgsConstructor
public class PaymentRestClient {

    private final RestClient restClient;
    private final PaymentServiceProperties paymentProperties;

    public PaymentResponse createPayment(PaymentRequest request) {
        return restClient.post()
                .uri(paymentProperties.getBaseUrl() + "/create-payment")
                .body(request)
                .retrieve()
                .body(PaymentResponse.class);
    }

    public PaymentResponse getPayment(Integer id) {
        return restClient.get()
                .uri(paymentProperties.getBaseUrl() + "api/v1/accounts/get-payment/{id}", id)
                .retrieve()
                .body(PaymentResponse.class);
    }
}

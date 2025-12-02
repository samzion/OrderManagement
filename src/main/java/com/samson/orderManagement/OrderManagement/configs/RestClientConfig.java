package com.samson.orderManagement.OrderManagement.configs;

import com.samson.orderManagement.OrderManagement.clients.PaymentRestClient;
import com.samson.orderManagement.OrderManagement.models.dtos.LoggedInUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(PaymentServiceProperties.class)
public class RestClientConfig {

    private final PaymentServiceProperties paymentServiceProperties;

    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .requestInterceptor((request, body, execution) -> {
                    String token = null;

                    // Get the current HTTP request
                    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                    if (attrs != null) {
                        HttpServletRequest httpRequest = attrs.getRequest();
                        String authHeader = httpRequest.getHeader("Authorization");

                        if (authHeader != null && authHeader.startsWith("Bearer ")) {
                            token = authHeader.substring(7);
                        }
                    }

                    if (token != null) {
                        request.getHeaders().set("Authorization", "Bearer " + token);
                    }

                    return execution.execute(request, body);
                })
                .baseUrl(paymentServiceProperties.getBaseUrl())
                .build();
    }

    @Bean
    public PaymentRestClient paymentRestClient(RestClient restClient) {
        return new PaymentRestClient(restClient, paymentServiceProperties);
    }
}

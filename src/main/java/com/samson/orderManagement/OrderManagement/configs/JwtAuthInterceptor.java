package com.samson.orderManagement.OrderManagement.configs;

import lombok.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;


public class JwtAuthInterceptor implements ClientHttpRequestInterceptor {
    @Override
    public @NonNull ClientHttpResponse intercept(
            org.springframework.http.@NonNull HttpRequest request, byte @NonNull [] body,
            @NonNull ClientHttpRequestExecution execution) throws IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getCredentials() != null) {
            String jwt = authentication.getCredentials().toString(); // ✅ Extract JWT
            request.getHeaders().set(HttpHeaders.AUTHORIZATION, "Bearer " + jwt);
        }

        return execution.execute(request, body);
    }
}

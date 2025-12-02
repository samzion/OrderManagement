package com.samson.orderManagement.OrderManagement.services;


import com.samson.orderManagement.OrderManagement.models.dtos.LoggedInUserDetails;
import com.samson.orderManagement.OrderManagement.models.dtos.MerchantDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static io.jsonwebtoken.Jwts.builder;
import static io.jsonwebtoken.Jwts.parser;

@Service
public class JWTService {

    private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 5; ;
    //initialize a secreteKey
    // You can use any random key, but it must be a 256-bit key (32 bytes) for HMAC-SHA256
    @Value("${jwt.secret.key}")
    private String jwtSecretKey;

    //generate a secret key method
    private SecretKey generateSecretKey(){
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }


    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(generateSecretKey()) // verifies signature
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public LoggedInUserDetails extractUserFromToken(String token) {
        Claims claims = extractAllClaims(token);

        LoggedInUserDetails user = new LoggedInUserDetails();
        user.setId(claims.get("id", Integer.class));
        user.setFirstName(claims.get("firstName", String.class));
        user.setLastName(claims.get("lastName", String.class));
        user.setEmail(claims.get("email", String.class));
        user.setAddress(claims.get("address", String.class));
        user.setGender(claims.get("gender", String.class));
        user.setRole(claims.get("role", String.class));

        // Handle merchant info if available
        if ("MERCHANT".equalsIgnoreCase(user.getRole()) && claims.get("merchant") != null) {
            Map<String, Object> merchantMap = (Map<String, Object>) claims.get("merchant");
            MerchantDto merchant = new MerchantDto();
            merchant.setId((Integer) merchantMap.get("id"));
            merchant.setUserId((Integer) merchantMap.get("userId"));
            merchant.setBusinessName((String) merchantMap.get("businessName"));
            merchant.setBusinessAddress((String) merchantMap.get("businessAddress"));
            merchant.setPhoneNumber((String) merchantMap.get("phoneNumber"));
            user.setMerchant(merchant);
        }

        return user;
    }
    public boolean isTokenValid(String token) {
        Date expiration = extractAllClaims(token).getExpiration();
        return expiration.after(new Date());
    }
}




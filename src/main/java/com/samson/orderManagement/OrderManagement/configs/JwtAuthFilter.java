package com.samson.orderManagement.OrderManagement.configs;


import com.samson.orderManagement.OrderManagement.models.dtos.LoggedInUserDetails;
import com.samson.orderManagement.OrderManagement.services.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JWTService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {


        final String requestTokenHeader = request.getHeader("Authorization"); //Extract the Authorization Header:

        //this token is actually concatenated with Bearer space("Bearer ")
        //Check for a Bearer Token:
        if(requestTokenHeader == null || !requestTokenHeader.startsWith("Bearer ")){
            filterChain.doFilter(request,response);
            return;
        }

        //Ensure that the token in the header is correctly formatted as "Bearer <your-jwt-token>".
        String token = requestTokenHeader.split("Bearer ")[1]; // Extract JWT token from the header
        LoggedInUserDetails userDetails = jwtService.extractUserFromToken(token); //generate the token

        //Check if userId is Present and the Security Context is Empty
        if(userDetails != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            //  Validate token
            if (jwtService.isTokenValid(token)) {

                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, // principal
                                null,
                                null // can include roles later
                        );

                authenticationToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }
        //Continue the Filter Chain
        filterChain.doFilter(request,response);
    }
}

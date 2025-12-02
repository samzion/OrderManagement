package com.samson.orderManagement.OrderManagement.configs;


import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MapperConfig {
    @Bean
    ModelMapper getMapper(){
        return new ModelMapper();
    }
}

package com.desafio.coupon.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI couponApiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Coupon API")
                        .version("v1")
                        .description("API for managing discount coupons"));
    }
}

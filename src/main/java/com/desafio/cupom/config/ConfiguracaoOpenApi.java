package com.desafio.cupom.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracaoOpenApi {

    @Bean
    public OpenAPI cupomApiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Cupons")
                        .version("v1")
                        .description("API para gerenciar cupons de desconto"));
    }
}

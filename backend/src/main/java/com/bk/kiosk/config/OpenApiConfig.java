package com.bk.kiosk.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI kioskOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Burger King Kiosk API")
                        .version("1.0")
                        .description("REST API for the self-order kiosk system"));
    }
}
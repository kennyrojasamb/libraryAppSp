package com.example.biblioteca.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Biblioteca API")
                .version("1.0.0")
                .description("API REST per la gestione della biblioteca")
                .contact(new Contact()
                    .name("Biblioteca Team")
                    .email("admin@biblioteca.com"))
            );
    }
}
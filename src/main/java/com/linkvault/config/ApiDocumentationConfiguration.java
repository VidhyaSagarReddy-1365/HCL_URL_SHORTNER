package com.linkvault.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class ApiDocumentationConfiguration implements WebMvcConfigurer {

    private final String swaggerEditorOrigin;

    public ApiDocumentationConfiguration(
            @Value("${app.swagger.editor.origin:http://localhost:8082}") String swaggerEditorOrigin
    ) {
        this.swaggerEditorOrigin = swaggerEditorOrigin;
    }

    @Bean
    public OpenAPI linkVaultOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("LinkVault URL Shortener API")
                        .description("API for creating short URLs, redirecting to destinations, and managing accounts.")
                        .version("1.0.0"));
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(swaggerEditorOrigin)
                .allowedMethods("GET", "POST", "OPTIONS")
                .allowedHeaders("Accept", "Content-Type")
                .maxAge(3600);
    }
}

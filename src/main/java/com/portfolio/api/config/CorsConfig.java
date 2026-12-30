package com.portfolio.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final ContatoProperties properties;

    public CorsConfig(ContatoProperties properties) {
        this.properties = properties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/contato")
                .allowedOrigins(properties.origensPermitidas().toArray(String[]::new))
                .allowedMethods("POST")
                .allowedHeaders("Content-Type");
    }
}

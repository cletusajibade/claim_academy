package com.claimacademy.petnamer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig {

    // Week 11 had an AnthropicClient @Bean here. GONE: Spring AI's auto-configuration
    // builds the Claude client from the spring.ai.anthropic.* properties.

    /** Let the React dev server (port 5173) call this API. */
    @Bean
    public WebMvcConfigurer cors(@Value("${app.cors.origin}") String origin) {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**").allowedOrigins(origin).allowedMethods("POST");
            }
        };
    }
}

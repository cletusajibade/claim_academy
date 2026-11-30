package com.claimacademy.petnamer;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Duration;

@Configuration
public class AppConfig {

    /** One Claude client for the whole app. The key is read from the environment. */
    @Bean
    public AnthropicClient anthropicClient(@Value("${app.ai.api-key}") String apiKey) {
        return AnthropicOkHttpClient.builder()
                .apiKey(apiKey.isBlank() ? "missing-key" : apiKey) // the app still starts without a key
                .timeout(Duration.ofSeconds(30))
                .build();
    }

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

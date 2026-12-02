package com.claimacademy.taskmanager.config;

import com.claimacademy.taskmanager.safety.AiRateLimitInterceptor;
import com.claimacademy.taskmanager.safety.AiRateLimiter;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AiRateLimiter limiter;

    public WebConfig(AiRateLimiter limiter) {
        this.limiter = limiter;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AiRateLimitInterceptor(limiter))
                .addPathPatterns("/api/tasks/suggest", "/api/tasks/improve", "/api/tasks/improve/**", "/api/assistant", "/api/help");
    }
}

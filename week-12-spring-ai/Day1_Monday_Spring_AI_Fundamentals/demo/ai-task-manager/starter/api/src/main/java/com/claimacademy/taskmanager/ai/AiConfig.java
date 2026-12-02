package com.claimacademy.taskmanager.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;

/**
 * Builds the AiClient the rest of the app uses, as layers (decorators):
 *
 *   SuggestionService → CachingAiClient → UsageTrackingAiClient → SpringAiClient → ChatClient → Claude
 *
 * Week 12 change: the bottom layer is now Spring AI. Spring Boot gives us a ChatClient.Builder
 * already configured from spring.ai.anthropic.* (key, model, timeout, retries).
 */
@Configuration
public class AiConfig {

    @Bean
    public AiClient aiClient(ChatClient.Builder chatClientBuilder,
                             @Value("${app.ai.cache.max-entries:500}") int cacheEntries,
                             @Value("${app.ai.cache.ttl-minutes:30}") long cacheMinutes,
                             UsageTracker tracker) {
        // >> TODO 4: build a ChatClient from chatClientBuilder and wrap it in a SpringAiClient
        AiClient claude = null;
        AiClient tracked = new UsageTrackingAiClient(claude, tracker);
        return new CachingAiClient(tracked, tracker, cacheEntries, Duration.ofMinutes(cacheMinutes), Clock.systemUTC());
    }
}

package com.claimacademy.taskmanager.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;

/**
 * Builds the AiClient the rest of the app uses, as layers (decorators):
 *
 *   SuggestionService → CachingAiClient → UsageTrackingAiClient → AnthropicAiClient → Claude
 *
 * A cache hit stops at the first layer, so it is never counted as a paid call.
 */
@Configuration
public class AiConfig {

    @Bean
    public AiClient aiClient(@Value("${app.ai.api-key}") String apiKey,
                             @Value("${app.ai.model}") String model,
                             @Value("${app.ai.timeout-seconds}") long timeoutSeconds,
                             @Value("${app.ai.cache.max-entries:500}") int cacheEntries,
                             @Value("${app.ai.cache.ttl-minutes:30}") long cacheMinutes,
                             UsageTracker tracker) {
        AiClient claude = new AnthropicAiClient(apiKey, model, timeoutSeconds);
        AiClient tracked = new UsageTrackingAiClient(claude, tracker);
        return new CachingAiClient(tracked, tracker, cacheEntries, Duration.ofMinutes(cacheMinutes), Clock.systemUTC());
    }
}

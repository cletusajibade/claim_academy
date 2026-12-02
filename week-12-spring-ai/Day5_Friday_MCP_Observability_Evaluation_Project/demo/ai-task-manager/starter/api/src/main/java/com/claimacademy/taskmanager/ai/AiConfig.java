package com.claimacademy.taskmanager.ai;

import com.claimacademy.taskmanager.ai.advisor.AiErrorAdvisor;
import com.claimacademy.taskmanager.ai.advisor.UsageAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.Duration;

/**
 * Tuesday: ONE shared ChatClient with the cross-cutting concerns as advisors.
 *
 *   any service → ChatClient → [AiErrorAdvisor → SimpleLoggerAdvisor → UsageAdvisor] → Claude
 *
 * Errors and usage are no longer decorators around AiClient: every ChatClient call gets them,
 * including SuggestionService, which now uses ChatClient directly for structured output.
 */
@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, UsageTracker tracker) {
        return builder
                .defaultAdvisors(
                        new AiErrorAdvisor(),            // SDK exceptions → AiException (outermost)
                        new SimpleLoggerAdvisor(),       // prompt + answer at DEBUG level
                        new UsageAdvisor(tracker))       // tokens → GET /api/ai/usage (innermost)
                .build();
    }

    /** ImproveService (text + streaming) still uses our AiClient interface, now on the shared ChatClient. */
    @Bean
    public AiClient aiClient(ChatClient chatClient,
                             @Value("${app.ai.cache.max-entries:500}") int cacheEntries,
                             @Value("${app.ai.cache.ttl-minutes:30}") long cacheMinutes,
                             UsageTracker tracker) {
        return new CachingAiClient(new SpringAiClient(chatClient), tracker,
                cacheEntries, Duration.ofMinutes(cacheMinutes), Clock.systemUTC());
    }
}

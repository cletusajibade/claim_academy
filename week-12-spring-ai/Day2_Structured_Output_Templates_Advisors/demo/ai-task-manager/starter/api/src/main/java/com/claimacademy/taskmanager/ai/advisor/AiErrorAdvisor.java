package com.claimacademy.taskmanager.ai.advisor;

import com.anthropic.errors.AnthropicIoException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.RateLimitException;
import com.claimacademy.taskmanager.ai.AiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.core.Ordered;
import reactor.core.publisher.Flux;

/**
 * Turns every SDK failure into our AiException, for EVERY call made with the shared ChatClient.
 * On Day 1 this code lived in SpringAiClient.translateErrors(); as an advisor it also covers
 * services that use ChatClient directly (SuggestionService today, the assistant tomorrow).
 *
 * Order: HIGHEST_PRECEDENCE = the OUTERMOST advisor, so it sees errors from everything inside.
 */
public class AiErrorAdvisor implements CallAdvisor, StreamAdvisor {

    private static final Logger log = LoggerFactory.getLogger(AiErrorAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        // >> TODO 1: call the rest of the chain (chain.nextCall(request)) inside try/catch.
        //    On a RuntimeException, throw translate(e) instead.
        throw new UnsupportedOperationException("TODO 1");
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {
        return chain.nextStream(request).onErrorMap(AiErrorAdvisor::translate);   // errors in a stream are signals
    }

    static RuntimeException translate(Throwable e) {
        if (e instanceof AiException ai) {
            return ai;                                          // already ours
        }
        if (e instanceof RateLimitException) {                 // 429 after the SDK's own retries
            log.warn("Claude rate limit hit: {}", e.getMessage());
            return AiException.busy(e);
        }
        if (e instanceof AnthropicServiceException http) {     // any other HTTP error from Anthropic
            log.error("Claude API error {}: {}", http.statusCode(), e.getMessage());
            return http.statusCode() == 401 || http.statusCode() == 403
                    ? AiException.notConfigured()              // missing or bad key
                    : AiException.unavailable(e);
        }
        if (e instanceof AnthropicIoException) {               // network problem / timeout
            log.error("Could not reach Claude: {}", e.getMessage());
            return AiException.unavailable(e);
        }
        return e instanceof RuntimeException r ? r : new IllegalStateException(e);   // not an AI problem: keep it
    }

    @Override
    public String getName() {
        return "AiErrorAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}

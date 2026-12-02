package com.claimacademy.petnamer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.core.Ordered;

/**
 * Our own ADVISOR: code that runs around every ChatClient call, like a servlet filter.
 *
 *   request  → [before] → next advisor ... → Claude
 *   response ← [after]  ← next advisor ... ←
 */
public class TokenLoggerAdvisor implements CallAdvisor {

    private static final Logger log = LoggerFactory.getLogger(TokenLoggerAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        long start = System.currentTimeMillis();

        ChatClientResponse response = chain.nextCall(request);       // ← the rest of the chain + Claude

        Usage usage = response.chatResponse().getMetadata().getUsage();
        log.info("AI call took {} ms: {} input + {} output tokens",
                System.currentTimeMillis() - start, usage.getPromptTokens(), usage.getCompletionTokens());
        return response;
    }

    @Override
    public String getName() {
        return "TokenLoggerAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 1;      // run last, right next to the model call
    }
}

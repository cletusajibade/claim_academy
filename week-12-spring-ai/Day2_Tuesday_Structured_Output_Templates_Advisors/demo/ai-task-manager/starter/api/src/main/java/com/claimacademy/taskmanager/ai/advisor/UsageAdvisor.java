package com.claimacademy.taskmanager.ai.advisor;

import com.claimacademy.taskmanager.ai.UsageTracker;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.core.Ordered;
import reactor.core.publisher.Flux;

/**
 * Records the tokens of every model call in UsageTracker (Week 11 Friday's cost report).
 * Replaces the UsageTrackingAiClient decorator: same job, but for every ChatClient call.
 *
 * Order: just before the model call (LOWEST_PRECEDENCE - 1). Wednesday this matters: with tools,
 * one question can mean several model calls, and each one passes through here.
 */
public class UsageAdvisor implements CallAdvisor, StreamAdvisor {

    private final UsageTracker tracker;

    public UsageAdvisor(UsageTracker tracker) {
        this.tracker = tracker;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        // >> TODO 2: let the call happen (chain.nextCall), record(...) the response, return it
        throw new UnsupportedOperationException("TODO 2");
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {
        // A stream is many small responses; the aggregator calls record(...) once, with the whole answer
        return new ChatClientMessageAggregator().aggregateChatClientResponse(chain.nextStream(request), this::record);
    }

    private void record(ChatClientResponse response) {
        if (response.chatResponse() == null) {
            return;
        }
        Usage usage = response.chatResponse().getMetadata().getUsage();
        tracker.record(
                usage.getPromptTokens() == null ? 0 : usage.getPromptTokens(),
                usage.getCompletionTokens() == null ? 0 : usage.getCompletionTokens());
    }

    @Override
    public String getName() {
        return "UsageAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 1;
    }
}

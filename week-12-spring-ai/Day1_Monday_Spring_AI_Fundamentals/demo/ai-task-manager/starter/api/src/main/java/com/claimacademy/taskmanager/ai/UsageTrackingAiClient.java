package com.claimacademy.taskmanager.ai;

import java.util.function.Consumer;

/** Decorator: does the real call through {@code next}, then records the tokens it used. */
public class UsageTrackingAiClient implements AiClient {

    private final AiClient next;
    private final UsageTracker tracker;

    public UsageTrackingAiClient(AiClient next, UsageTracker tracker) {
        this.next = next;
        this.tracker = tracker;
    }

    @Override
    public AiAnswer complete(AiRequest request) {
        AiAnswer answer = next.complete(request);
        tracker.recordCall(answer);
        return answer;
    }

    @Override
    public AiAnswer stream(AiRequest request, Consumer<String> onText) {
        AiAnswer answer = next.stream(request, onText);
        tracker.recordCall(answer);
        return answer;
    }

    @Override
    public long countInputTokens(AiRequest request) {
        return next.countInputTokens(request);
    }
}

package com.claimacademy.taskmanager.ai;

import java.util.function.Consumer;

/**
 * Our own interface in front of the AI library (Week 11: the Anthropic SDK, Week 12: Spring AI).
 * Services depend on this, not on a library — so tests can pass a lambda and the library can change.
 */
@FunctionalInterface
public interface AiClient {

    /** Non-streaming: wait for the whole answer. */
    AiAnswer complete(AiRequest request);

    /**
     * Streaming: onText is called with each piece of text as it arrives; the full answer is returned at the end.
     * The default just calls complete() and sends the text in one piece, so test fakes stay one-line lambdas.
     */
    default AiAnswer stream(AiRequest request, Consumer<String> onText) {
        AiAnswer answer = complete(request);
        onText.accept(answer.text());
        return answer;
    }

    /**
     * How many input tokens would this request cost? The default is the rough rule of thumb
     * (about 4 characters per token in English). Spring AI has no token-count call, so this is what we use.
     */
    default long countInputTokens(AiRequest request) {
        int chars = request.system().length() + request.userMessage().length();
        return Math.max(1, chars / 4);
    }
}

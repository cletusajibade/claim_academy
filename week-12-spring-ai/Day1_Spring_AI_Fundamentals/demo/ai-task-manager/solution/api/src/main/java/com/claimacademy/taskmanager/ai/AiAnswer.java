package com.claimacademy.taskmanager.ai;

/** What we get back: the text plus the facts we need for validation and cost tracking. */
public record AiAnswer(String text, String stopReason, long inputTokens, long outputTokens) {

    /** true when Claude ran out of max_tokens mid-answer: the text is cut off. */
    public boolean truncated() {
        return "max_tokens".equals(stopReason);
    }
}

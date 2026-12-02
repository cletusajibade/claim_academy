package com.claimacademy.taskmanager.ai;

/** What we send to the model: a system prompt, one user message, and an output limit. */
public record AiRequest(String system, String userMessage, long maxTokens) {
}

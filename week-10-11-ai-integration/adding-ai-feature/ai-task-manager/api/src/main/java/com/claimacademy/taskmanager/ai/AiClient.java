package com.claimacademy.taskmanager.ai;

/**
 * Our own interface in front of the Claude SDK.
 * Services depend on this, not on com.anthropic.* — so tests can pass a lambda instead of calling Claude.
 */
@FunctionalInterface
public interface AiClient {

    AiAnswer complete(AiRequest request);
}

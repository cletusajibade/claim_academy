package com.claimacademy.taskmanager.ai;

/**
 * Something went wrong talking to the AI. {@code userMessage} is safe to show in the UI;
 * {@code retryable} tells the front end whether a "Try again" button makes sense.
 */
public class AiException extends RuntimeException {

    private final int httpStatus;
    private final boolean retryable;

    public AiException(int httpStatus, String userMessage, boolean retryable, Throwable cause) {
        super(userMessage, cause);
        this.httpStatus = httpStatus;
        this.retryable = retryable;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public boolean isRetryable() {
        return retryable;
    }

    // ---- the situations we handle, with messages a user can act on ----

    public static AiException notConfigured() {
        return new AiException(503, "AI features are not set up on this server yet.", false, null);
    }

    public static AiException busy(Throwable cause) {
        return new AiException(503, "The AI service is busy right now. Please try again in a minute.", true, cause);
    }

    public static AiException unavailable(Throwable cause) {
        return new AiException(502, "The AI service could not be reached. Please try again.", true, cause);
    }

    public static AiException badOutput(String why) {
        return new AiException(502, "The AI gave an answer we could not use (" + why + "). Please try again.", true, null);
    }
}

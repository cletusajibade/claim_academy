package com.claimacademy.taskmanager.improve;

/**
 * The front end shows original and improved side by side; the USER decides which one to keep.
 * redacted = true tells the UI that personal data was removed before calling the AI.
 */
public record ImproveResponse(String original, String improved, boolean redacted) {
}

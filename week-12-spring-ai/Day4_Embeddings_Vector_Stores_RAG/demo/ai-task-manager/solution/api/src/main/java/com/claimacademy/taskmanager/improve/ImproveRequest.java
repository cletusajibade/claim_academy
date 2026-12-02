package com.claimacademy.taskmanager.improve;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body for POST /api/tasks/improve. Blank and too-long input never reach Claude. */
public record ImproveRequest(
        @NotBlank(message = "Write a description first, then ask the AI to improve it")
        @Size(max = 500, message = "Description must be at most 500 characters")
        String description
) {
}

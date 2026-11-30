package com.claimacademy.taskmanager.suggest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body for POST /api/tasks/suggest. Same limits as TaskRequest: we never send Claude more than we'd store. */
public record SuggestRequest(
        @NotBlank(message = "Enter a title first")
        @Size(max = 100, message = "Title must be at most 100 characters")
        String title,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description
) {
}

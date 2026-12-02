package com.claimacademy.petnamer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What the browser sends:  { "description": "a lazy orange cat who loves boxes" } */
public record NameRequest(
        @NotBlank(message = "Describe your pet first")
        @Size(max = 200, message = "Keep the description under 200 characters")
        String description
) {
}

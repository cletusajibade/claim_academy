package com.claimacademy.taskmanager.assistant;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST   /api/assistant              {"sessionId": "...", "message": "What is due this week?"}  → {"reply": "..."}
 * DELETE /api/assistant/{sessionId}  → forget the conversation
 *
 * The browser makes up the sessionId (a random UUID). In a real app with logins, tie sessions to the
 * logged-in user on the server, so nobody can read another user's conversation by guessing an id.
 */
@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final AssistantService assistantService;

    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping
    public AssistantReply chat(@Valid @RequestBody AssistantRequest request) {
        return new AssistantReply(assistantService.chat(request.sessionId(), request.message().strip()));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> endConversation(@PathVariable String sessionId) {
        assistantService.endConversation(sessionId);
        return ResponseEntity.noContent().build();
    }

    public record AssistantRequest(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9-]{8,64}", message = "Invalid session id")
            String sessionId,
            @NotBlank(message = "Type a message first")
            @Size(max = 1000, message = "Keep messages under 1000 characters")
            String message) {
    }

    public record AssistantReply(String reply) {
    }
}

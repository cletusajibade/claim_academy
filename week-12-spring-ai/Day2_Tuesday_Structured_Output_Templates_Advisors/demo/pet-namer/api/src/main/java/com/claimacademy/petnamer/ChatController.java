package com.claimacademy.petnamer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * MEMORY: the model remembers nothing between calls. Session memory stores the conversation
 * and sends the recent turns again with every new message.
 *
 *   POST /api/chat {"sessionId": "abc", "message": "Names for a lazy orange cat"}
 *   POST /api/chat {"sessionId": "abc", "message": "Make them all start with B"}   ← "them" works!
 */
@RestController
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder, SessionService sessionService) {
        this.chatClient = builder
                .defaultSystem("You are a playful pet-name assistant. Keep answers under 80 words.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())   // store + replay the session
                .build();
    }

    @PostMapping("/api/chat")
    public ChatReply chat(@Valid @RequestBody ChatMessage message) {
        String reply = chatClient.prompt()
                .user(message.message())
                .advisors(SessionAdvisors.session(message.sessionId()))           // WHICH conversation
                .call()
                .content();
        return new ChatReply(reply);
    }

    public record ChatMessage(
            @NotBlank @Size(max = 100) String sessionId,
            @NotBlank @Size(max = 500) String message) {
    }

    public record ChatReply(String reply) {
    }
}

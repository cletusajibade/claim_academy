package com.claimacademy.shelter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ShelterController {

    private final ChatClient chatClient;
    private final ShelterRepository repository;

    public ShelterController(ChatClient.Builder builder, ShelterTools tools, ShelterRepository repository) {
        this.chatClient = builder
                .defaultSystem("""
                        You are the assistant of a small pet shelter. Be warm and brief (under 80 words).
                        Only talk about pets the tools return: never invent a pet.
                        Reserve a pet only when the visitor clearly asks for it.
                        """)
                .defaultTools(tools)                         // ← every call may use these tools
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
        this.repository = repository;
    }

    /** POST /api/shelter/chat {"visitor": "Ana", "message": "Do you have a calm dog?"} */
    @PostMapping("/api/shelter/chat")
    public Reply chat(@Valid @RequestBody Question question) {
        String answer = chatClient.prompt()
                .user(question.message())
                .toolContext(Map.of("visitor", question.visitor()))   // our data, for the tools only
                .call()
                .content();
        return new Reply(answer);
    }

    /** Check the "database" yourself: did the model really reserve a pet? */
    @GetMapping("/api/shelter/pets")
    public List<Pet> pets() {
        return repository.findAll();
    }

    public record Question(@NotBlank @Size(max = 50) String visitor,
                           @NotBlank @Size(max = 500) String message) {
    }

    public record Reply(String reply) {
    }
}

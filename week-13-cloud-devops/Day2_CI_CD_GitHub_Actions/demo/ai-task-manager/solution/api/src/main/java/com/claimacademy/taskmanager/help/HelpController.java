package com.claimacademy.taskmanager.help;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/help {"question": "How many vacation days do I get?"} → {"answer": "...", "sources": ["vacation-policy.md"]} */
@RestController
@RequestMapping("/api/help")
public class HelpController {

    private final HelpService helpService;

    public HelpController(HelpService helpService) {
        this.helpService = helpService;
    }

    @PostMapping
    public HelpService.HelpAnswer ask(@Valid @RequestBody HelpQuestion question) {
        return helpService.ask(question.question().strip());
    }

    public record HelpQuestion(
            @NotBlank(message = "Type a question first")
            @Size(max = 300, message = "Keep questions under 300 characters")
            String question) {
    }
}

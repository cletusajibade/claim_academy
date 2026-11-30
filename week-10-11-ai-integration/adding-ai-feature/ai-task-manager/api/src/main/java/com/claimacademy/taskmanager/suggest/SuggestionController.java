package com.claimacademy.taskmanager.suggest;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /api/tasks/suggest  {"title": "...", "description": "..."}  →  {"subtasks": ["...", "...", "..."]}
 * The browser calls OUR server; only our server calls Claude. The API key never leaves the backend.
 */
@RestController
@RequestMapping("/api/tasks")
public class SuggestionController {

    private final SuggestionService suggestionService;

    public SuggestionController(SuggestionService suggestionService) {
        this.suggestionService = suggestionService;
    }

    @PostMapping("/suggest")
    public SuggestResponse suggest(@Valid @RequestBody SuggestRequest request) {
        return suggestionService.suggest(request);
    }
}

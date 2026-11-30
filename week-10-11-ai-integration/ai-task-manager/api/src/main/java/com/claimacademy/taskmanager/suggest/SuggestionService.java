package com.claimacademy.taskmanager.suggest;

import com.claimacademy.taskmanager.ai.AiAnswer;
import com.claimacademy.taskmanager.ai.AiClient;
import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.ai.AiRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SuggestionService {

    static final int COUNT = 3;
    static final int MAX_LENGTH = 100;

    private final AiClient ai;
    private final ObjectMapper objectMapper;

    public SuggestionService(AiClient ai, ObjectMapper objectMapper) {
        this.ai = ai;
        this.objectMapper = objectMapper;
    }

    public SuggestResponse suggest(SuggestRequest request) {
        // Step 2: call Claude (from the backend, with the key from the environment)
        AiAnswer answer = ai.complete(new AiRequest(
                SuggestionPrompts.SYSTEM,
                SuggestionPrompts.userMessage(request.title().strip(), request.description()),
                300));

        // Step 4: validate EVERYTHING before the user sees it
        return new SuggestResponse(validate(answer));
    }

    List<String> validate(AiAnswer answer) {
        if (answer.truncated()) {
            throw AiException.badOutput("the answer was cut off");
        }
        String text = answer.text() == null ? "" : answer.text().strip();
        if (text.isEmpty()) {
            throw AiException.badOutput("the answer was empty");
        }

        JsonNode subtasks;
        try {
            int start = text.indexOf('{');
            int end = text.lastIndexOf('}');
            if (start < 0 || end < start) {
                throw AiException.badOutput("no JSON in the answer");
            }
            subtasks = objectMapper.readTree(text.substring(start, end + 1)).path("subtasks");
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw AiException.badOutput("the JSON was invalid");
        }
        if (!subtasks.isArray()) {
            throw AiException.badOutput("no subtasks list");
        }

        Set<String> clean = new LinkedHashSet<>();          // keeps order, drops duplicates
        for (JsonNode item : subtasks) {
            String value = item.isTextual() ? item.asText().strip() : "";
            if (!value.isEmpty() && value.length() <= MAX_LENGTH) {
                clean.add(value);
            }
        }
        if (clean.size() < COUNT) {
            throw AiException.badOutput("expected " + COUNT + " usable subtasks, got " + clean.size());
        }
        return new ArrayList<>(clean).subList(0, COUNT);
    }
}

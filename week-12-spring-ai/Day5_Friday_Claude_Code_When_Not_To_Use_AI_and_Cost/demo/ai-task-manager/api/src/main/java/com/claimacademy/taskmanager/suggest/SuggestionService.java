package com.claimacademy.taskmanager.suggest;

import com.claimacademy.taskmanager.ai.AiAnswer;
import com.claimacademy.taskmanager.ai.AiClient;
import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.ai.AiRequest;
import com.claimacademy.taskmanager.safety.PiiRedactor;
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
    private final PiiRedactor redactor;

    public SuggestionService(AiClient ai, ObjectMapper objectMapper, PiiRedactor redactor) {
        this.ai = ai;
        this.objectMapper = objectMapper;
        this.redactor = redactor;
    }

    public SuggestResponse suggest(SuggestRequest request) {
        // Thursday: strip personal data before it leaves our server
        String title = redactor.redact(request.title().strip()).text();
        String description = redactor.redact(request.description()).text();

        AiAnswer answer = ai.complete(new AiRequest(
                SuggestionPrompts.SYSTEM,
                SuggestionPrompts.userMessage(title, description),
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

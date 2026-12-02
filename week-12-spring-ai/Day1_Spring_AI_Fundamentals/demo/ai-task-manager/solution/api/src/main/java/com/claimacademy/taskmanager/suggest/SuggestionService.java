package com.claimacademy.taskmanager.suggest;

import com.claimacademy.taskmanager.ai.AiAnswer;
import com.claimacademy.taskmanager.ai.AiClient;
import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.ai.AiRequest;
import com.claimacademy.taskmanager.safety.PiiRedactor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SuggestionService {

    static final int COUNT = 3;
    static final int MAX_LENGTH = 100;

    private final AiClient ai;
    private final JsonMapper jsonMapper;      // Boot 4 = Jackson 3 (package tools.jackson)
    private final PiiRedactor redactor;

    public SuggestionService(AiClient ai, JsonMapper jsonMapper, PiiRedactor redactor) {
        this.ai = ai;
        this.jsonMapper = jsonMapper;
        this.redactor = redactor;
    }

    public SuggestResponse suggest(SuggestRequest request) {
        // Week 11 Day 4: strip personal data before it leaves our server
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

        SubtaskList parsed;
        try {
            int start = text.indexOf('{');
            int end = text.lastIndexOf('}');
            if (start < 0 || end < start) {
                throw AiException.badOutput("no JSON in the answer");
            }
            parsed = jsonMapper.readValue(text.substring(start, end + 1), SubtaskList.class);
        } catch (JacksonException e) {                 // Jackson 3 exceptions are unchecked
            throw AiException.badOutput("the JSON was invalid");
        }
        if (parsed.subtasks() == null) {
            throw AiException.badOutput("no subtasks list");
        }

        Set<String> clean = new LinkedHashSet<>();          // keeps order, drops duplicates
        for (String item : parsed.subtasks()) {
            String value = item == null ? "" : item.strip();
            if (!value.isEmpty() && value.length() <= MAX_LENGTH) {
                clean.add(value);
            }
        }
        if (clean.size() < COUNT) {
            throw AiException.badOutput("expected " + COUNT + " usable subtasks, got " + clean.size());
        }
        return new ArrayList<>(clean).subList(0, COUNT);
    }

    /** The JSON shape we asked for: {"subtasks": ["...", "...", "..."]} */
    record SubtaskList(List<String> subtasks) {
    }
}

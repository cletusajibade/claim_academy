package com.claimacademy.taskmanager.suggest;

import com.claimacademy.taskmanager.ai.AiAnswer;
import com.claimacademy.taskmanager.ai.AiClient;
import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.ai.AiRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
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
        // TODO C — make SuggestionServiceTest pass. Throw AiException.badOutput("...") when:
        //   1. answer.truncated()                         → "the answer was cut off"
        //   2. the text is empty                          → "the answer was empty"
        //   3. there is no {...} in the text              → "no JSON in the answer"
        //      (parse text.substring(start, end + 1) with objectMapper.readTree(...).path("subtasks"))
        //   4. the JSON is invalid                        → "the JSON was invalid"
        //   5. "subtasks" is not an array                 → "no subtasks list"
        //   6. fewer than COUNT non-blank, unique items ≤ MAX_LENGTH
        //                                                 → "expected 3 usable subtasks, got N"
        // Then return the first COUNT items.
        //throw AiException.badOutput("TODO C: validation not written yet");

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
            int end = text.indexOf('}');

            if (start < 0 || end < start) {
                throw AiException.badOutput("no JSON in the answer");
            }

            subtasks = objectMapper.readTree(text.substring(start, end + 1)).path("subtasks");

        } catch (JsonProcessingException e) {
            throw AiException.badOutput("The JSON was invalid");
        }

        if (!subtasks.isArray()) {
            throw AiException.badOutput("no subtasks list");
        }

        Set<String> clean = new LinkedHashSet<>(); // keeps the order, drops duplicates
        for (JsonNode item : subtasks) {
            String value = item.isTextual() ? item.asText().strip() : "";
            if(!value.isEmpty() && value.length() <=MAX_LENGTH){
                clean.add(value);
            }
        }

        if(clean.size()<COUNT){
            throw AiException.badOutput("expected " + COUNT + " usable subtasks, got " + clean.size());
        }

        return new ArrayList<>(clean).subList(0, COUNT);
    }
}

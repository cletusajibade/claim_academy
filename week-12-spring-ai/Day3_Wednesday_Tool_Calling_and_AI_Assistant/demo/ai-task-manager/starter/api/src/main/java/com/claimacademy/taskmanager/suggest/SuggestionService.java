package com.claimacademy.taskmanager.suggest;

import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.safety.PiiRedactor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Tuesday: structured output. Monday's indexOf('{') + readValue + JSON checks are gone:
 * .entity(SubtaskList.class) asks Claude for JSON matching the record and converts it.
 * What stays is the BUSINESS validation: right number, not blank, not too long, no duplicates.
 */
@Service
public class SuggestionService {

    static final int COUNT = 3;
    static final int MAX_LENGTH = 100;

    private final ChatClient chatClient;
    private final PiiRedactor redactor;
    private final Resource systemPrompt;
    private final Resource userPrompt;

    public SuggestionService(ChatClient chatClient, PiiRedactor redactor,
                             @Value("classpath:/prompts/suggest-system.st") Resource systemPrompt,
                             @Value("classpath:/prompts/suggest-user.st") Resource userPrompt) {
        this.chatClient = chatClient;
        this.redactor = redactor;
        this.systemPrompt = systemPrompt;
        this.userPrompt = userPrompt;
    }

    public SuggestResponse suggest(SuggestRequest request) {
        // strip personal data before it leaves our server (Week 11 Thursday)
        String title = redactor.redact(request.title().strip()).text();
        String description = redactor.redact(request.description()).text();

        SubtaskList answer;
        try {
            answer = chatClient.prompt()
                    .system(s -> s.text(systemPrompt).param("count", COUNT))
                    .user(u -> u.text(userPrompt)
                            .param("title", title)
                            .param("description", description == null || description.isBlank() ? "(none)" : description))
                    .options(ChatOptions.builder().maxTokens(300))
                    .call()
                    .entity(SubtaskList.class);          // JSON → record, done by Spring AI
        } catch (JacksonException e) {                    // not JSON, wrong shape, or cut off by max tokens
            throw AiException.badOutput("the answer was not the JSON we asked for");
        }
        return new SuggestResponse(validate(answer));
    }

    List<String> validate(SubtaskList answer) {
        if (answer == null || answer.subtasks() == null) {
            throw AiException.badOutput("no subtasks list");
        }
        Set<String> clean = new LinkedHashSet<>();          // keeps order, drops duplicates
        for (String item : answer.subtasks()) {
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

    /** The shape we want back. Spring AI turns this record into a JSON schema for the prompt. */
    record SubtaskList(List<String> subtasks) {
    }
}

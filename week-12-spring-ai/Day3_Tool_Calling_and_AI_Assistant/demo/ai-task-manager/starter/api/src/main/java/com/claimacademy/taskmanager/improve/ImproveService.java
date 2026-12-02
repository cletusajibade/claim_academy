package com.claimacademy.taskmanager.improve;

import com.claimacademy.taskmanager.ai.AiAnswer;
import com.claimacademy.taskmanager.ai.AiClient;
import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.ai.AiRequest;
import com.claimacademy.taskmanager.safety.PiiRedactor;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

@Service
public class ImproveService {

    static final int MAX_LENGTH = 500;          // same limit as Task.description
    private static final long MAX_TOKENS = 400;

    private final AiClient ai;
    private final PiiRedactor redactor;

    public ImproveService(AiClient ai, PiiRedactor redactor) {
        this.ai = ai;
        this.redactor = redactor;
    }

    /** Non-streaming: one request, one validated answer. */
    public ImproveResponse improve(ImproveRequest request) {
        PiiRedactor.Result safe = redactor.redact(request.description().strip());
        AiAnswer answer = ai.complete(aiRequest(safe.text()));
        return new ImproveResponse(request.description(), validate(answer, safe.text()), safe.changed());
    }

    /** Streaming: pieces go to the browser as they arrive; validation can only happen at the END. */
    public ImproveResponse improveStreaming(ImproveRequest request, Consumer<String> onText) {
        PiiRedactor.Result safe = redactor.redact(request.description().strip());
        AiAnswer answer = ai.stream(aiRequest(safe.text()), onText);
        return new ImproveResponse(request.description(), validate(answer, safe.text()), safe.changed());
    }

    private AiRequest aiRequest(String description) {
        return new AiRequest(ImprovePrompts.SYSTEM, ImprovePrompts.userMessage(description), MAX_TOKENS);
    }

    /** Output validation: the checks that make an AI answer safe to show and to save. */
    String validate(AiAnswer answer, String sentDescription) {
        if (answer.truncated()) {
            throw AiException.badOutput("the answer was cut off");
        }
        String text = answer.text() == null ? "" : answer.text().strip();
        // models sometimes wrap the answer in quotes even when told not to
        if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
            text = text.substring(1, text.length() - 1).strip();
        }
        if (text.isEmpty()) {
            throw AiException.badOutput("the answer was empty");
        }
        if (text.length() > MAX_LENGTH) {
            throw AiException.badOutput("the answer was too long to save");
        }
        if (text.equalsIgnoreCase(sentDescription)) {
            throw AiException.badOutput("nothing was changed");
        }
        return text;
    }
}

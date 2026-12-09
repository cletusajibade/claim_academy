package com.claimacademy.taskmanager.ai.advisor;

import com.claimacademy.taskmanager.safety.PiiRedactor;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.core.Ordered;

/**
 * Week 11's PiiRedactor as an advisor: the user's message is cleaned BEFORE it reaches the
 * model AND before session memory stores it (memory runs at HIGHEST_PRECEDENCE + 200).
 *
 * BaseAdvisor = you only write before(...) and after(...); it handles call AND stream for you.
 */
public class PiiRedactionAdvisor implements BaseAdvisor {

    private final PiiRedactor redactor;

    public PiiRedactionAdvisor(PiiRedactor redactor) {
        this.redactor = redactor;
    }

    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        String text = request.prompt().getUserMessage().getText();
        PiiRedactor.Result result = redactor.redact(text);
        if (!result.changed()) {
            return request;
        }
        return request.mutate()
                .prompt(request.prompt().augmentUserMessage(result.text()))   // same prompt, cleaned user text
                .build();
    }

    @Override
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        return response;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 100;     // after AiErrorAdvisor, before memory
    }
}

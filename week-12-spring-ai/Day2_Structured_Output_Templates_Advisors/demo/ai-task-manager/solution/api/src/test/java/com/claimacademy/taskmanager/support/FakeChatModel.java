package com.claimacademy.taskmanager.support;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Plays Claude in tests: answers with the text you set, and remembers every prompt it was sent.
 * Everything above the model (ChatClient, advisors, structured output, our services) runs for real.
 */
public class FakeChatModel implements ChatModel {

    private final List<Prompt> prompts = new CopyOnWriteArrayList<>();
    private volatile String reply = "";
    private volatile RuntimeException failure;

    public void reply(String text) {
        this.reply = text;
        this.failure = null;
    }

    public void fail(RuntimeException e) {
        this.failure = e;
    }

    public List<Prompt> prompts() {
        return prompts;
    }

    public void reset() {
        prompts.clear();
        reply("");
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        prompts.add(prompt);
        if (failure != null) {
            throw failure;
        }
        var metadata = ChatGenerationMetadata.builder().finishReason("end_turn").build();
        return new ChatResponse(List.of(new Generation(new AssistantMessage(reply), metadata)));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        return Flux.just(call(prompt));
    }
}

package com.claimacademy.taskmanager.ai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests OUR translation code with a fake ChatModel (a lambda): no key, no network, no cost.
 * ChatModel has one abstract method, call(Prompt), so a lambda can stand in for Claude.
 */
class SpringAiClientTest {

    private static ChatResponse reply(String text, String finishReason) {
        var metadata = ChatGenerationMetadata.builder().finishReason(finishReason).build();
        return new ChatResponse(List.of(new Generation(new AssistantMessage(text), metadata)));
    }

    private static SpringAiClient clientFor(ChatModel fake) {
        return new SpringAiClient(ChatClient.create(fake));
    }

    @Test
    void returnsTheTextAndAFinishedStopReason() {
        AiAnswer answer = clientFor(prompt -> reply("Pick a date", "end_turn"))
                .complete(new AiRequest("Be brief", "Plan the offsite", 100));

        assertThat(answer.text()).isEqualTo("Pick a date");
        assertThat(answer.truncated()).isFalse();
    }

    @Test
    void anAnswerCutOffByMaxTokensIsMarkedTruncated() {
        AiAnswer answer = clientFor(prompt -> reply("{\"subtasks\": [\"A\"", "max_tokens"))
                .complete(new AiRequest("Be brief", "Plan the offsite", 10));

        assertThat(answer.truncated()).isTrue();
    }

    @Test
    void sendsOurSystemPromptUserMessageAndTokenLimit() {
        AtomicReference<Prompt> sent = new AtomicReference<>();
        clientFor(prompt -> {
            sent.set(prompt);                    // capture what Spring AI would send to Claude
            return reply("ok", "end_turn");
        }).complete(new AiRequest("Be brief", "Plan the offsite", 123));

        assertThat(sent.get().getSystemMessage().getText()).isEqualTo("Be brief");
        assertThat(sent.get().getUserMessage().getText()).isEqualTo("Plan the offsite");
        assertThat(sent.get().getOptions().getMaxTokens()).isEqualTo(123);
    }
}

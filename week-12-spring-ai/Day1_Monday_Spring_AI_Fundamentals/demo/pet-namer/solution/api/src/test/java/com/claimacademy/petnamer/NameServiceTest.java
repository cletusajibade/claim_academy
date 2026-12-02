package com.claimacademy.petnamer;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Tests with a FAKE ChatModel: no API key, no network, no cost. */
class NameServiceTest {

    /** ChatModel has one abstract method, call(Prompt), so a lambda can play Claude. */
    private static NameService serviceAnswering(String text) {
        ChatModel fake = prompt -> new ChatResponse(List.of(new Generation(new AssistantMessage(text))));
        return new NameService(ChatClient.builder(fake), JsonMapper.builder().build());
    }

    @Test
    void returnsThreeGoodNamesFromTheModel() {
        var service = serviceAnswering("""
                {"names": [{"name": "Biscuit", "meaning": "Warm and orange"},
                           {"name": "Boxer", "meaning": "Loves boxes"},
                           {"name": "Nap", "meaning": "Sleeps all day"}]}""");

        assertThat(service.suggestNames("a lazy orange cat").names())
                .extracting("name").containsExactly("Biscuit", "Boxer", "Nap");
    }

    @Test
    void acceptsJsonInsideCodeFences() {
        var service = serviceAnswering("```json\n{\"names\": [{\"name\": \"A\"}, {\"name\": \"B\"}, {\"name\": \"C\"}]}\n```");

        assertThat(service.suggestNames("a dog").names()).extracting("name").containsExactly("A", "B", "C");
    }

    @Test
    void rejectsProse() {
        assertThatThrownBy(() -> serviceAnswering("What a cute cat! How about Biscuit?").suggestNames("a cat"))
                .isInstanceOf(AiAnswerException.class);
    }

    @Test
    void rejectsTooFewUsableNames() {
        var service = serviceAnswering(
                "{\"names\": [{\"name\": \"Biscuit\"}, {\"name\": \"\"}, {\"name\": \"A name that is far too long\"}]}");

        assertThatThrownBy(() -> service.suggestNames("a cat"))
                .isInstanceOf(AiAnswerException.class)
                .hasMessageContaining("only came up with 1");
    }
}

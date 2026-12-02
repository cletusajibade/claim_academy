package com.claimacademy.petnamer;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.core.io.ClassPathResource;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** A fake ChatModel plays Claude: no key, no network, no cost. */
class NameServiceTest {

    private final AtomicReference<Prompt> sent = new AtomicReference<>();

    private NameService serviceAnswering(String json) {
        ChatModel fake = prompt -> {
            sent.set(prompt);
            return new ChatResponse(List.of(new Generation(new AssistantMessage(json))));
        };
        return new NameService(ChatClient.builder(fake),
                new ClassPathResource("prompts/pet-namer-system.st"),
                new ClassPathResource("prompts/pet-names.st"));
    }

    @Test
    void turnsTheJsonIntoOurRecord() {
        var service = serviceAnswering("""
                {"names": [{"name": "Biscuit", "meaning": "Warm and orange"},
                           {"name": "Boxer", "meaning": "Loves boxes"},
                           {"name": "Nap", "meaning": "Sleeps all day"}]}""");

        assertThat(service.suggestNames("a lazy orange cat").names())
                .extracting(NameResponse.PetName::name).containsExactly("Biscuit", "Boxer", "Nap");
    }

    @Test
    void fillsTheTemplateAndAsksForJson() {
        serviceAnswering("{\"names\": [{\"name\": \"A\"}, {\"name\": \"B\"}, {\"name\": \"C\"}]}")
                .suggestNames("a lazy orange cat");

        String userText = sent.get().getUserMessage().getText();
        assertThat(userText).contains("Suggest 3 names", "a lazy orange cat");   // {count} and {description}
        assertThat(userText).contains("JSON");          // added by .entity(): the format instructions
    }

    @Test
    void codeFencesAreCleanedUpForUs() {
        var service = serviceAnswering("```json\n{\"names\": [{\"name\": \"A\"}, {\"name\": \"B\"}, {\"name\": \"C\"}]}\n```");

        assertThat(service.suggestNames("a dog").names()).hasSize(3);
    }

    @Test
    void proseIsRejected() {
        assertThatThrownBy(() -> serviceAnswering("What a cute cat! How about Biscuit?").suggestNames("a cat"))
                .isInstanceOf(AiAnswerException.class);
    }

    @Test
    void aValidShapeWithBadContentIsStillRejected() {
        var service = serviceAnswering(
                "{\"names\": [{\"name\": \"Biscuit\"}, {\"name\": \"\"}, {\"name\": \"A name that is far too long\"}]}");

        assertThatThrownBy(() -> service.suggestNames("a cat"))
                .isInstanceOf(AiAnswerException.class)
                .hasMessageContaining("only came up with 1");
    }
}

package com.claimacademy.hello;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** A fake ChatModel plays Claude: no key, no network, no cost. */
class HomeworkControllerTest {

    private final AtomicReference<Prompt> sent = new AtomicReference<>();
    private final ChatModel fake = prompt -> {
        sent.set(prompt);
        return new ChatResponse(List.of(new Generation(new AssistantMessage("¡Hola!"))));
    };
    private final HomeworkController controller = new HomeworkController(ChatClient.builder(fake));

    @Test
    void translateFillsTheTemplateAndUsesTheTranslatorRules() {
        assertThat(controller.translate("Hello", "Spanish")).isEqualTo("¡Hola!");

        assertThat(sent.get().getSystemMessage().getText()).contains("translation ONLY");
        assertThat(sent.get().getUserMessage().getText()).contains("Translate into Spanish:", "Hello");
    }

    @Test
    void bracesInTheUserTextAreJustData() {
        // The Part A question: a { in the TEXT does not break the template, because it is a parameter VALUE
        controller.translate("Use {braces} like this: if (x) { y(); }", "French");

        assertThat(sent.get().getUserMessage().getText()).contains("if (x) { y(); }");
    }

    @Test
    void badInputIsRejectedBeforeTheModelIsCalled() {
        assertThatThrownBy(() -> controller.translate(" ", "Spanish")).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> controller.translate("x".repeat(1001), "Spanish")).isInstanceOf(ResponseStatusException.class);
        assertThat(sent.get()).isNull();                        // no tokens spent
    }

    @Test
    void explainHasItsOwnSystemMessage() {
        controller.explain("recursion").collectList().block();

        assertThat(sent.get().getSystemMessage().getText()).contains("150 words");
        assertThat(sent.get().getUserMessage().getText()).isEqualTo("Explain recursion.");
    }
}

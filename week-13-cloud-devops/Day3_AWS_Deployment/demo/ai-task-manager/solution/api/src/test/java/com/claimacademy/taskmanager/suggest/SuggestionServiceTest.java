package com.claimacademy.taskmanager.suggest;

import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.safety.PiiRedactor;
import com.claimacademy.taskmanager.support.FakeChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Claude is replaced by FakeChatModel: we test OUR prompt and validation, with no key and no network. */
class SuggestionServiceTest {

    private final SuggestRequest request = new SuggestRequest("Plan team offsite", null);
    private final FakeChatModel model = new FakeChatModel();
    private final SuggestionService service = new SuggestionService(ChatClient.create(model), new PiiRedactor(),
            new ClassPathResource("prompts/suggest-system.st"), new ClassPathResource("prompts/suggest-user.st"));

    @Test
    void returnsThreeSubtasks() {
        model.reply("{\"subtasks\": [\"Pick a date\", \"Book a venue\", \"Send invites\"]}");

        assertThat(service.suggest(request).subtasks())
                .containsExactly("Pick a date", "Book a venue", "Send invites");
    }

    @Test
    void fillsTheTemplatesAndAsksForJson() {
        model.reply("{\"subtasks\": [\"A\", \"B\", \"C\"]}");

        service.suggest(new SuggestRequest("Plan team offsite", "Email me at ana@example.com"));

        var prompt = model.prompts().get(0);
        assertThat(prompt.getSystemMessage().getText()).contains("Exactly 3 subtasks");        // {count}
        assertThat(prompt.getUserMessage().getText())
                .contains("Title: Plan team offsite", "[EMAIL]")                          // {title}, redacted
                .doesNotContain("ana@example.com")
                .contains("JSON");                                                         // added by .entity()
    }

    @Test
    void codeFencesAreCleanedUpForUs() {
        model.reply("```json\n{\"subtasks\": [\"A\", \"B\", \"C\"]}\n```");

        assertThat(service.suggest(request).subtasks()).hasSize(3);
    }

    @Test
    void keepsOnlyTheFirstThreeAndDropsBlanksAndDuplicates() {
        model.reply("{\"subtasks\": [\"A\", \" \", \"A\", \"B\", \"C\", \"D\"]}");

        assertThat(service.suggest(request).subtasks()).containsExactly("A", "B", "C");
    }

    @Test
    void proseInsteadOfJsonIsRejected() {
        model.reply("Sure! First, pick a date...");

        assertThatThrownBy(() -> service.suggest(request))
                .isInstanceOf(AiException.class)
                .hasMessageContaining("not the JSON");
    }

    @Test
    void cutOffJsonIsRejected() {
        model.reply("{\"subtasks\": [\"A\", \"B\"");

        assertThatThrownBy(() -> service.suggest(request)).isInstanceOf(AiException.class);
    }

    @Test
    void tooFewSubtasksIsRejected() {
        model.reply("{\"subtasks\": [\"Only one\"]}");

        assertThatThrownBy(() -> service.suggest(request))
                .isInstanceOf(AiException.class)
                .hasMessageContaining("got 1");
    }
}

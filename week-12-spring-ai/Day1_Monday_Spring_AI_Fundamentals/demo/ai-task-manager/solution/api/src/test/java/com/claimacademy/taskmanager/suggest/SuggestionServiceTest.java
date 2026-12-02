package com.claimacademy.taskmanager.suggest;

import com.claimacademy.taskmanager.ai.AiAnswer;
import com.claimacademy.taskmanager.ai.AiClient;
import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.safety.PiiRedactor;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Claude is replaced by a lambda: we test OUR validation, with no key and no network. */
class SuggestionServiceTest {

    private final SuggestRequest request = new SuggestRequest("Plan team offsite", null);

    private SuggestionService serviceReplying(String text, String stopReason) {
        AiClient fake = r -> new AiAnswer(text, stopReason, 50, 40);
        return new SuggestionService(fake, JsonMapper.builder().build(), new PiiRedactor());
    }

    private SuggestionService serviceReplying(String text) {
        return serviceReplying(text, "end_turn");
    }

    @Test
    void returnsThreeSubtasks() {
        var service = serviceReplying("{\"subtasks\": [\"Pick a date\", \"Book a venue\", \"Send invites\"]}");

        assertThat(service.suggest(request).subtasks())
                .containsExactly("Pick a date", "Book a venue", "Send invites");
    }

    @Test
    void acceptsJsonWrappedInCodeFences() {
        var service = serviceReplying("```json\n{\"subtasks\": [\"A\", \"B\", \"C\"]}\n```");

        assertThat(service.suggest(request).subtasks()).hasSize(3);
    }

    @Test
    void keepsOnlyTheFirstThreeAndDropsBlanksAndDuplicates() {
        var service = serviceReplying("{\"subtasks\": [\"A\", \" \", \"A\", \"B\", \"C\", \"D\"]}");

        assertThat(service.suggest(request).subtasks()).containsExactly("A", "B", "C");
    }

    @Test
    void emptyAnswerIsRejected() {
        assertThatThrownBy(() -> serviceReplying("").suggest(request))
                .isInstanceOf(AiException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void proseInsteadOfJsonIsRejected() {
        assertThatThrownBy(() -> serviceReplying("Sure! First, pick a date...").suggest(request))
                .isInstanceOf(AiException.class)
                .hasMessageContaining("no JSON");
    }

    @Test
    void tooFewSubtasksIsRejected() {
        assertThatThrownBy(() -> serviceReplying("{\"subtasks\": [\"Only one\"]}").suggest(request))
                .isInstanceOf(AiException.class)
                .hasMessageContaining("got 1");
    }

    @Test
    void cutOffAnswerIsRejected() {
        assertThatThrownBy(() -> serviceReplying("{\"subtasks\": [\"A\", \"B\"", "max_tokens").suggest(request))
                .isInstanceOf(AiException.class)
                .hasMessageContaining("cut off");
    }
}

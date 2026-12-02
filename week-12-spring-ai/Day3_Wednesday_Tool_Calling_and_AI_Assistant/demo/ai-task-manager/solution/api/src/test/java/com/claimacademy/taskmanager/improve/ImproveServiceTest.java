package com.claimacademy.taskmanager.improve;

import com.claimacademy.taskmanager.ai.AiAnswer;
import com.claimacademy.taskmanager.ai.AiClient;
import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.ai.AiRequest;
import com.claimacademy.taskmanager.safety.PiiRedactor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImproveServiceTest {

    private static ImproveService replying(String text) {
        AiClient fake = r -> new AiAnswer(text, "end_turn", 40, 30);
        return new ImproveService(fake, new PiiRedactor());
    }

    @Test
    void returnsOriginalAndImprovedSideBySide() {
        var result = replying("Book a venue for the March offsite.").improve(new ImproveRequest("venue stuff"));

        assertThat(result.original()).isEqualTo("venue stuff");
        assertThat(result.improved()).isEqualTo("Book a venue for the March offsite.");
        assertThat(result.redacted()).isFalse();
    }

    @Test
    void personalDataNeverReachesTheAi() {
        AtomicReference<AiRequest> sent = new AtomicReference<>();
        AiClient spy = r -> {
            sent.set(r);
            return new AiAnswer("Email [EMAIL] about the invoice.", "end_turn", 1, 1);
        };

        var result = new ImproveService(spy, new PiiRedactor())
                .improve(new ImproveRequest("email ana@example.com re invoice"));

        assertThat(sent.get().userMessage()).doesNotContain("ana@example.com").contains("[EMAIL]");
        assertThat(result.redacted()).isTrue();
    }

    @Test
    void stripsQuotesTheModelAddedAnyway() {
        var result = replying("\"Call the landlord about the leak.\"").improve(new ImproveRequest("leak"));

        assertThat(result.improved()).isEqualTo("Call the landlord about the leak.");
    }

    @Test
    void emptyTooLongOrUnchangedAnswersAreRejected() {
        assertThatThrownBy(() -> replying("   ").improve(new ImproveRequest("x")))
                .isInstanceOf(AiException.class).hasMessageContaining("empty");
        assertThatThrownBy(() -> replying("a".repeat(501)).improve(new ImproveRequest("x")))
                .isInstanceOf(AiException.class).hasMessageContaining("too long");
        assertThatThrownBy(() -> replying("Fix the bug").improve(new ImproveRequest("fix the bug")))
                .isInstanceOf(AiException.class).hasMessageContaining("nothing was changed");
    }

    @Test
    void streamingSendsPiecesAndStillValidatesAtTheEnd() {
        AiClient streamingFake = new AiClient() {
            @Override
            public AiAnswer complete(AiRequest request) {
                throw new UnsupportedOperationException();
            }

            @Override
            public AiAnswer stream(AiRequest request, java.util.function.Consumer<String> onText) {
                onText.accept("Call the ");
                onText.accept("landlord.");
                return new AiAnswer("Call the landlord.", "end_turn", 1, 1);
            }
        };
        List<String> pieces = new ArrayList<>();

        var result = new ImproveService(streamingFake, new PiiRedactor())
                .improveStreaming(new ImproveRequest("landlord"), pieces::add);

        assertThat(pieces).containsExactly("Call the ", "landlord.");
        assertThat(result.improved()).isEqualTo("Call the landlord.");
    }
}

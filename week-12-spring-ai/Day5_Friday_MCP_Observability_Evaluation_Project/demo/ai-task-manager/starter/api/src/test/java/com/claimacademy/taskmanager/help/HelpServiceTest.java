package com.claimacademy.taskmanager.help;

import com.claimacademy.taskmanager.safety.PiiRedactor;
import com.claimacademy.taskmanager.support.FakeChatModel;
import com.claimacademy.taskmanager.support.FakeEmbeddingModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SimpleVectorStore;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Real RAG pipeline (vector store, retriever, augmenter); fake embeddings and a fake model. */
class HelpServiceTest {

    private final FakeChatModel model = new FakeChatModel();
    private final SimpleVectorStore store = SimpleVectorStore.builder(new FakeEmbeddingModel()).build();

    HelpServiceTest() {
        store.add(List.of(
                new Document("Every full-time team member gets 20 vacation days per year.",
                        Map.of("source", "vacation-policy.md")),
                new Document("Meals while travelling are covered up to 50 dollars per day.",
                        Map.of("source", "expense-policy.md"))));
    }

    private HelpService service(double threshold) {
        return new HelpService(ChatClient.create(model), store, new PiiRedactor(), threshold, 1);
    }

    @Test
    void putsTheMostSimilarChunkInThePromptAndReturnsItsSource() {
        model.reply("You get 20 vacation days per year.");

        var answer = service(0.1).ask("How many vacation days does a team member get per year?");

        String sent = model.lastPrompt().getUserMessage().getText();
        assertThat(sent).contains("20 vacation days per year")            // the retrieved chunk
                .contains("How many vacation days");                       // the question
        assertThat(answer.sources()).containsExactly("vacation-policy.md");
    }

    @Test
    void withNothingRelevantTheModelIsToldItCannotAnswer() {
        model.reply("Sorry, I can't answer that.");

        var answer = service(0.99).ask("What is the wifi password?");      // nothing that similar

        assertThat(model.lastPrompt().getUserMessage().getText()).contains("outside your knowledge base");
        assertThat(answer.sources()).isEmpty();
    }
}

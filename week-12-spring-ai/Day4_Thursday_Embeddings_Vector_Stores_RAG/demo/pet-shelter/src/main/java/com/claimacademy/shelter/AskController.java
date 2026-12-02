package com.claimacademy.shelter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * RAG part 2, RETRIEVAL + GENERATION, on every question:
 *
 *   question → embed it → find the closest chunks → put them in the prompt → Claude answers from them
 */
@RestController
public class AskController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public AskController(ChatClient.Builder builder, VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        this.chatClient = builder
                .defaultSystem("You answer questions about the pet shelter. Be brief and friendly.")
                // QuestionAnswerAdvisor does retrieval + "answer only from this context" for us
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(SearchRequest.builder().topK(3).similarityThreshold(0.4).build())
                        .build())
                .build();
    }

    /** Step 1 alone: which chunks are closest to the question? No LLM involved. */
    @GetMapping("/api/shelter/search")
    public List<Hit> search(@RequestParam String q) {
        return vectorStore.similaritySearch(SearchRequest.builder().query(q).topK(3).build())
                .stream()
                .map(d -> new Hit(d.getMetadata().get("source"), d.getScore(), d.getText()))
                .toList();
    }

    /** The full RAG answer, plus the sources it was based on. */
    @PostMapping("/api/shelter/ask")
    public Answer ask(@Valid @RequestBody Question question) {
        ChatResponse response = chatClient.prompt()
                .user(question.question())
                .call()
                .chatResponse();

        List<Document> used = response.getMetadata().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
        List<Object> sources = used == null ? List.of()
                : used.stream().map(d -> d.getMetadata().get("source")).distinct().toList();
        return new Answer(response.getResult().getOutput().getText(), sources);
    }

    public record Question(@NotBlank @Size(max = 300) String question) {
    }

    public record Answer(String answer, List<Object> sources) {
    }

    public record Hit(Object source, Double score, String text) {
    }
}

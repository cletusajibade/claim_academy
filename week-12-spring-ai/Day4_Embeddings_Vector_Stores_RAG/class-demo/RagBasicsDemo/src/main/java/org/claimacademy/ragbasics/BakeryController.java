package org.claimacademy.ragbasics;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BakeryController {
    private final ChatClient plainClient; // this is straight to Claude, no RAG yet
    private final ChatClient ragClient;
    private final SimpleVectorStore vectorStore; // An in-mem

    public BakeryController(ChatClient.Builder builder, EmbeddingModel embeddingModel) {
        this.vectorStore = SimpleVectorStore.builder(embeddingModel).build();
        this.plainClient = builder
                .defaultSystem("You are the assistant of Sunny Bakery. Answer in at most two sentences")
                .build();

        // 1: How to search - the rules for picking facts from our vector store
        SearchRequest howToSearch = SearchRequest.builder()
                .topK(3)
                .similarityThreshold(0.4)
                .build();

        //2. The RAG helper: before Claude answers, search our vector store with the above rules
        QuestionAnswerAdvisor ragAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(howToSearch)
                .build();

        //3. Logger: A helper that prints every prompt and response (needs DEBUG logging, configured in the properties file)
        SimpleLoggerAdvisor logger = new SimpleLoggerAdvisor();

        //4. mutate(): Make a copy of the plain client (i.e, the same System prompt and the plainClient is unchanged
        ChatClient.Builder copy = plainClient.mutate();
        copy.defaultAdvisors(ragAdvisor, logger);
        this.ragClient = copy.build();
    }

    //{"text":"...", "source":"..."}
    @PostMapping("/facts")
    public String populateVectorStore(@RequestBody Fact fact) {
        Document doc = new Document(fact.text(), Map.of("source", fact.source()));
        vectorStore.add(List.of(doc));
        return "Stored: " + fact.text();
    }

    // GET localhost:8080/api/ask/plain?q=Do you do delivery
    @GetMapping("/ask/plain")
    public String askPlain(@RequestParam String q) {
        return plainClient.prompt()
                .user(q)
                .call()
                .content();
    }

    @GetMapping("/ask")
    public Answer ask(@RequestParam String q) {
        ChatResponse response = ragClient.prompt()
                .user(q)
                .call()
                .chatResponse();

        List<Document> used = response.getMetadata().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
        List<String> sources = new ArrayList<>();

        if (used != null) {
            for (Document d : used) {
                sources.add(d.getMetadata().get("source") + ": " + d.getText());
            }
        }

        return new Answer(response.getResult().getOutput().getText(), sources);
    }

    public record Fact(String text, String source) {
    }

    public record Answer(String answer, List<String> sources) {
    }

}

package com.claimacademy.embeddings;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * STEP 1  /api/embed       text → a list of numbers (a vector)
 * STEP 2  /api/similarity  two texts → how close their meanings are
 * STEP 3  /api/search      a question → the closest sentences from a small "database"
 */
@RestController
@RequestMapping("/api")
public class PlaygroundController {

    /** Our tiny knowledge base: 12 sentences in 5 topics. Notice: few words repeat between topics. */
    static final List<Document> SENTENCES = List.of(
            doc("My cat sleeps all day in a cardboard box.", "pets"),
            doc("Dogs need a long walk every morning.", "pets"),
            doc("Our puppy chewed my new shoes.", "pets"),
            doc("Full-time employees get 20 vacation days per year.", "work"),
            doc("Annual leave must be requested two weeks in advance.", "work"),
            doc("Meals on business trips are reimbursed up to 50 dollars.", "money"),
            doc("The stock market fell sharply today.", "money"),
            doc("Java records are immutable data classes.", "code"),
            doc("Spring Boot creates and wires beans for you.", "code"),
            doc("A NullPointerException means a variable was null.", "code"),
            doc("It will rain heavily tomorrow afternoon.", "weather"),
            doc("Bring an umbrella, a storm is coming.", "weather"));

    private final EmbeddingModel embeddingModel;
    private final SimpleVectorStore store;

    public PlaygroundController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
        this.store = SimpleVectorStore.builder(embeddingModel).build();
        this.store.add(SENTENCES);          // embeds all 12 sentences once, at startup
    }

    // STEP 1 ─ /api/embed?text=My cat loves boxes
    @GetMapping("/embed")
    public Embedded embed(@RequestParam String text) {
        float[] vector = embeddingModel.embed(text);
        return new Embedded(text, vector.length, Arrays.copyOf(vector, 8));   // show only the first 8 numbers
    }

    // STEP 2 ─ /api/similarity?a=How much time off do I get?&b=Employees get 20 vacation days per year.
    @GetMapping("/similarity")
    public Compared similarity(@RequestParam String a, @RequestParam String b) {
        double score = Similarity.cosine(embeddingModel.embed(a), embeddingModel.embed(b));
        return new Compared(a, b, Math.round(score * 1000) / 1000.0, Similarity.describe(score));
    }

    // STEP 3 ─ /api/search?q=How much time off do I get?&topK=3&threshold=0.3
    @GetMapping("/search")
    public List<Hit> search(@RequestParam String q,
                            @RequestParam(defaultValue = "3") int topK,
                            @RequestParam(defaultValue = "0.0") double threshold) {
        return store.similaritySearch(SearchRequest.builder()
                        .query(q)                          // embedded with the SAME model
                        .topK(topK)                        // at most this many results
                        .similarityThreshold(threshold)    // only results at least this similar
                        .build())
                .stream()
                .map(d -> new Hit(Math.round(d.getScore() * 1000) / 1000.0, d.getMetadata().get("topic"), d.getText()))
                .toList();
    }

    private static Document doc(String text, String topic) {
        return new Document(text, Map.of("topic", topic));
    }

    public record Embedded(String text, int dimensions, float[] first8Numbers) {
    }

    public record Compared(String a, String b, double score, String meaning) {
    }

    public record Hit(double score, Object topic, String text) {
    }
}

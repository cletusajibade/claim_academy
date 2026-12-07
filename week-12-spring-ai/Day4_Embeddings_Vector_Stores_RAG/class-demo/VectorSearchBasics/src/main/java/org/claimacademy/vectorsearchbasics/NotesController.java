package org.claimacademy.vectorsearchbasics;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class NotesController {
    private final EmbeddingModel embeddingModel;
    private final SimpleVectorStore store;

    public NotesController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
        this.store = SimpleVectorStore.builder(embeddingModel).build();
    }

    @PostMapping("/notes")
    public String add(@RequestBody Note note) {
        store.add(List.of(new Document(note.text(), Map.of("tag", note.tag()))));
        return "Saved: " + note.text();
    }

    @GetMapping("/search")
    public List<Hit> search(@RequestParam String q,
                            @RequestParam(defaultValue = "3") int topK,
                            @RequestParam(defaultValue = "0.0") double threshold) {
        return store.similaritySearch(
                        SearchRequest.builder()
                                .query(q)
                                .topK(topK)
                                .similarityThreshold(threshold)
                                .build())
                .stream()
                .map(doc -> new Hit(doc.getText(), doc.getMetadata().get("tag"), doc.getScore()))
                .toList();

    }

    @GetMapping("/compare")
    public Comparison compare(@RequestParam String a, @RequestParam String b) {
        double score = SimpleVectorStore.EmbeddingMath.cosineSimilarity(embeddingModel.embed(a), embeddingModel.embed(b));
        return new Comparison(a, b, score);
    }

    public record Note(String text, String tag) {
    }

    public record Hit(String text, Object tag, double score) {
    }

    public record Comparison(String a, String b, double score) {
    }
}

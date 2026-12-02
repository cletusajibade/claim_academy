package com.claimacademy.taskmanager.help;

import com.claimacademy.taskmanager.ai.AiException;
import com.claimacademy.taskmanager.ai.advisor.PiiRedactionAdvisor;
import com.claimacademy.taskmanager.safety.PiiRedactor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Answers questions about the team handbook with RAG (Retrieval-Augmented Generation):
 *
 *   question → [PII advisor] → [RAG advisor: embed the question, find similar chunks,
 *              put them in the prompt] → Claude answers from those chunks → answer + sources
 */
@Service
public class HelpService {

    private final ChatClient chatClient;

    public HelpService(ChatClient chatClient, VectorStore handbookStore, PiiRedactor redactor,
                       @Value("${app.help.similarity-threshold:0.45}") double similarityThreshold,
                       @Value("${app.help.top-k:4}") int topK) {
        var rag = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(handbookStore)
                        .similarityThreshold(similarityThreshold)
                        .topK(topK)
                        .build())
                .queryAugmenter(ContextualQueryAugmenter.builder()
                        .allowEmptyContext(false)        // nothing relevant found → "I can't answer", not a guess
                        .build())
                .build();

        this.chatClient = chatClient.mutate()
                .defaultSystem("You answer questions about the team handbook of a software company. "
                        + "Be brief: at most 4 sentences.")
                .defaultAdvisors(new PiiRedactionAdvisor(redactor), rag)
                .build();
    }

    public HelpAnswer ask(String question) {
        Result result = answerWithContext(question);
        return new HelpAnswer(result.answer(), sourcesOf(result.documents()));
    }

    /** The answer AND the chunks it was based on. Friday's evaluation test needs both. */
    Result answerWithContext(String question) {
        ChatResponse response = chatClient.prompt()
                .user(question)
                .options(ChatOptions.builder().maxTokens(400))
                .call()
                .chatResponse();

        String answer = response == null || response.getResult() == null ? null
                : response.getResult().getOutput().getText();
        if (answer == null || answer.isBlank()) {
            throw AiException.badOutput("the answer was empty");
        }
        // The chunks the RAG advisor put in the prompt are in the response metadata
        List<Document> used = response.getMetadata().get(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT);
        return new Result(answer.strip(), used == null ? List.of() : used);
    }

    /** Show where the answer came from: the file names, without duplicates. */
    private static List<String> sourcesOf(List<Document> documents) {
        return documents.stream()
                .map(d -> d.getMetadata().get("source"))
                .filter(Objects::nonNull)
                .map(Object::toString)
                .distinct()
                .toList();
    }

    record Result(String answer, List<Document> documents) {
    }

    public record HelpAnswer(String answer, List<String> sources) {
    }
}

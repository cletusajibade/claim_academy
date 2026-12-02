package com.claimacademy.taskmanager.help;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The vector store for the team handbook. SimpleVectorStore keeps vectors in memory:
 * perfect for a few documents. For thousands, swap in PGvector (spring-ai-starter-vector-store-pgvector):
 * the rest of the code only knows the VectorStore interface, so nothing else changes.
 */
@Configuration
public class HandbookConfig {

    @Bean
    public VectorStore handbookStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}

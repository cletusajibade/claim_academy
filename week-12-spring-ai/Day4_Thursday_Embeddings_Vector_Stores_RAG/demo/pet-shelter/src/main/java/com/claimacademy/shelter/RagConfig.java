package com.claimacademy.shelter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * RAG part 1, INGESTION (the "ETL" pipeline), done once at startup:
 *
 *   read the files  →  split into chunks  →  embed each chunk (a vector)  →  store in the vector store
 *   TextReader         TokenTextSplitter      EmbeddingModel (local ONNX)     SimpleVectorStore
 */
@Configuration
public class RagConfig {

    private static final Logger log = LoggerFactory.getLogger(RagConfig.class);

    @Bean
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel,
                                         @Value("classpath:/docs/*.md") Resource[] docs,
                                         @Value("${app.rag.vector-file}") File vectorFile) {
        SimpleVectorStore store = SimpleVectorStore.builder(embeddingModel).build();

        if (vectorFile.exists()) {                          // embedded on an earlier run: just load
            store.load(vectorFile);
            log.info("Loaded vectors from {}", vectorFile);
            return store;
        }

        List<Document> documents = new ArrayList<>();
        for (Resource doc : docs) {
            documents.addAll(new TextReader(doc).get());    // metadata "source" = the file name
        }
        List<Document> chunks = TokenTextSplitter.builder()
                .withChunkSize(200)                         // tokens per chunk: small docs, small chunks
                .build()
                .apply(documents);

        store.add(chunks);                                  // ← calls the embedding model for every chunk
        vectorFile.getParentFile().mkdirs();
        store.save(vectorFile);
        log.info("Embedded {} chunks from {} files and saved them to {}", chunks.size(), docs.length, vectorFile);
        return store;
    }
}

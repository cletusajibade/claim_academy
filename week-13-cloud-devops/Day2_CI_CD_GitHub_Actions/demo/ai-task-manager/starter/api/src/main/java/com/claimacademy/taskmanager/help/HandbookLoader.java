package com.claimacademy.taskmanager.help;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * INGESTION at startup:  read → split → embed → store.
 * Runs once when the app starts (ApplicationRunner), like the DataLoader that seeds the tasks.
 */
@Component
public class HandbookLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(HandbookLoader.class);

    private final VectorStore store;
    private final Resource[] files;

    public HandbookLoader(VectorStore store, @Value("classpath:/handbook/*.md") Resource[] files) {
        this.store = store;
        this.files = files;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<Document> pages = new ArrayList<>();
        for (Resource file : files) {
            pages.addAll(new TextReader(file).get());          // metadata "source" = file name
        }
        List<Document> chunks = TokenTextSplitter.builder()
                .withChunkSize(200)                             // ~150 words per chunk
                .build()
                .apply(pages);
        store.add(chunks);                                      // embeds every chunk (local model: free)
        log.info("Handbook: {} files → {} chunks in the vector store", files.length, chunks.size());
    }
}

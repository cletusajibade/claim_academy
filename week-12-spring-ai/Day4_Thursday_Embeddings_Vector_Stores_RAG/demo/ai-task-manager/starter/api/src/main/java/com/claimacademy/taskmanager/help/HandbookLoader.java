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
        // >> TODO A: the ingestion pipeline
        //    1. read every file with new TextReader(file).get() into one List<Document>
        //    2. split: TokenTextSplitter.builder().withChunkSize(200).build().apply(pages)
        //    3. store.add(chunks)   (this is where every chunk is embedded)
        //    4. log how many files and chunks you loaded
        List<Document> chunks = new ArrayList<>();
        log.info("Handbook: {} files → {} chunks in the vector store", files.length, chunks.size());
    }
}

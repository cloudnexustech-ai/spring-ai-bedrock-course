package com.cloudnexustech.ep03;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads the bank's documents into PgVector:
 * read the files, split them into chunks, embed each chunk with Titan, and store it.
 */
@Service
class IngestionService {

    private final VectorStore vectorStore;
    private final ResourcePatternResolver resources = new PathMatchingResourcePatternResolver();
    private final JdbcTemplate jdbc;

    @Value("${rag.chunk-size}")
    int chunkSize;

    IngestionService(VectorStore vectorStore, JdbcTemplate jdbc) {
        this.vectorStore = vectorStore;
        this.jdbc = jdbc;
    }

    IngestResult ingest() throws IOException {
        // 1. Read: one Document per file, tagged with the file name
        List<Document> documents = new ArrayList<>();
        Resource[] files = resources.getResources("classpath:docs/*.md");
        for (Resource file : files) {
            TextReader reader = new TextReader(file);
            reader.getCustomMetadata().put("file", file.getFilename());
            documents.addAll(reader.read());
        }

        // 2. Split: small chunks, so each one is about a single topic
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(chunkSize)
                .withMinChunkSizeChars(100)
                .withMinChunkLengthToEmbed(10)
                .withMaxNumChunks(10_000)
                .withKeepSeparator(true)
                .build();
        List<Document> chunks = splitter.apply(documents);

        // 3. Start clean, so running ingest twice does not store duplicates
        jdbc.update("TRUNCATE TABLE vector_store");

        // 4. Embed + store: the vector store calls Titan for each chunk, then saves it
        vectorStore.add(chunks);

        return new IngestResult(files.length, chunks.size());
    }

    record IngestResult(int files, int chunks) {
    }
}

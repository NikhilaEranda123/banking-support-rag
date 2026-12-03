package com.nikhila.bankassistant.ingestion;

import com.nikhila.bankassistant.embedding.EmbeddingClient;
import com.nikhila.bankassistant.retrieval.ChunkRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final Chunker chunker = new Chunker();
    private final EmbeddingClient embeddingClient;
    private final ChunkRepository repository;

    public IngestionService(EmbeddingClient embeddingClient, ChunkRepository repository) {
        this.embeddingClient = embeddingClient;
        this.repository = repository;
    }

    public int ingestAll() throws IOException {
        Resource[] files = new PathMatchingResourcePatternResolver().getResources("classpath:faq/*.md");
        int total = 0;
        for (Resource file : files) {
            String docId = file.getFilename().replaceFirst("\\.md$", "");
            String markdown = file.getContentAsString(StandardCharsets.UTF_8);
            int stored = ingestDocument(docId, markdown);
            log.info("Ingested {} ({} chunks)", docId, stored);
            total += stored;
        }
        return total;
    }

    public int ingestDocument(String docId, String markdown) {
        List<Chunker.Chunk> chunks = chunker.chunk(docId, markdown);
        if (chunks.isEmpty()) {
            return 0;
        }
        List<float[]> embeddings = new ArrayList<>();
        for (Chunker.Chunk chunk : chunks) {
            embeddings.add(embeddingClient.embed(textToEmbed(chunk)));
        }
        repository.replaceDocument(docId, chunks, embeddings, embeddingClient.modelName());
        return chunks.size();
    }

    static String textToEmbed(Chunker.Chunk chunk) {
        return chunk.docTitle() + " - " + chunk.section() + "\n" + chunk.content();
    }
}
package com.nikhila.bankassistant.retrieval;

import com.nikhila.bankassistant.embedding.EmbeddingClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RetrievalService {

    public static final String FALLBACK_MESSAGE = "I don't know, please contact support.";

    public record Result(List<RetrievedChunk> candidates, List<RetrievedChunk> relevant) {
        public boolean hasRelevantContent() {
            return !relevant.isEmpty();
        }
    }

    private final EmbeddingClient embeddingClient;
    private final ChunkRepository repository;
    private final int topK;
    private final double minSimilarity;

    public RetrievalService(EmbeddingClient embeddingClient,
                            ChunkRepository repository,
                            @Value("${rag.top-k:4}") int topK,
                            @Value("${rag.min-similarity:0.65}") double minSimilarity) {
        this.embeddingClient = embeddingClient;
        this.repository = repository;
        this.topK = topK;
        this.minSimilarity = minSimilarity;
    }

    public Result retrieve(String question) {
        if (question == null || question.isBlank()) {
            return new Result(List.of(), List.of());
        }
        float[] queryEmbedding = embeddingClient.embed(question.trim());
        List<RetrievedChunk> candidates = repository.findNearest(queryEmbedding, topK);
        List<RetrievedChunk> relevant = candidates.stream()
                .filter(c -> c.similarity() >= minSimilarity)
                .toList();
        return new Result(candidates, relevant);
    }
}
package com.nikhila.bankassistant.retrieval;

import com.nikhila.bankassistant.embedding.EmbeddingClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RetrievalServiceTest {

    private static final float[] QUERY_VECTOR = {0.1f, 0.2f};

    @Mock
    private EmbeddingClient embeddingClient;

    @Mock
    private ChunkRepository repository;

    private RetrievalService service;

    @BeforeEach
    void setUp() {
        service = new RetrievalService(embeddingClient, repository, 4, 0.65);
    }

    private static RetrievedChunk chunk(long id, double similarity) {
        return new RetrievedChunk(id, "doc", "Title", "Section", "text " + id, similarity);
    }

    @Test
    void keepsOnlyChunksAtOrAboveThreshold() {
        when(embeddingClient.embed("late fee")).thenReturn(QUERY_VECTOR);
        when(repository.findNearest(QUERY_VECTOR, 4))
                .thenReturn(List.of(chunk(1, 0.80), chunk(2, 0.65), chunk(3, 0.50)));

        RetrievalService.Result result = service.retrieve("late fee");

        assertThat(result.candidates()).hasSize(3);
        assertThat(result.relevant()).extracting(RetrievedChunk::id).containsExactly(1L, 2L);
        assertThat(result.hasRelevantContent()).isTrue();
    }

    @Test
    void hasNoRelevantContentWhenNothingClearsThreshold() {
        when(embeddingClient.embed("weather in sydney")).thenReturn(QUERY_VECTOR);
        when(repository.findNearest(QUERY_VECTOR, 4))
                .thenReturn(List.of(chunk(1, 0.40), chunk(2, 0.35)));

        RetrievalService.Result result = service.retrieve("weather in sydney");

        assertThat(result.relevant()).isEmpty();
        assertThat(result.hasRelevantContent()).isFalse();
        assertThat(result.candidates()).hasSize(2);
    }

    @Test
    void blankQuestionDoesNotCallEmbeddingOrDatabase() {
        RetrievalService.Result blank = service.retrieve("   ");
        RetrievalService.Result nothing = service.retrieve(null);

        assertThat(blank.hasRelevantContent()).isFalse();
        assertThat(nothing.hasRelevantContent()).isFalse();
        verifyNoInteractions(embeddingClient, repository);
    }

    @Test
    void trimsQuestionAndAsksRepositoryForConfiguredTopK() {
        when(embeddingClient.embed("hello")).thenReturn(QUERY_VECTOR);
        when(repository.findNearest(any(float[].class), eq(4))).thenReturn(List.of());

        service.retrieve("  hello  ");

        verify(embeddingClient).embed("hello");
        verify(repository).findNearest(QUERY_VECTOR, 4);
    }
}
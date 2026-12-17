package com.nikhila.bankassistant.ingestion;

import com.nikhila.bankassistant.embedding.EmbeddingClient;
import com.nikhila.bankassistant.retrieval.ChunkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngestionServiceTest {

    @Mock
    private EmbeddingClient embeddingClient;

    @Mock
    private ChunkRepository repository;

    private IngestionService service;

    @BeforeEach
    void setUp() {
        service = new IngestionService(embeddingClient, repository);
    }

    @Test
    void embedsEveryChunkAndStoresThem() {
        when(embeddingClient.embed(anyString())).thenReturn(new float[]{0.1f, 0.2f});
        when(embeddingClient.modelName()).thenReturn("test-model");

        int stored = service.ingestDocument("doc", "# Title\n\n## A\ntext a\n\n## B\ntext b\n");

        assertThat(stored).isEqualTo(2);
        verify(embeddingClient, times(2)).embed(anyString());
        verify(repository).replaceDocument(eq("doc"), anyList(), anyList(), eq("test-model"));
    }

    @Test
    void doesNothingForBlankDocument() {
        int stored = service.ingestDocument("doc", "   ");

        assertThat(stored).isZero();
        verify(embeddingClient, never()).embed(anyString());
        verifyNoInteractions(repository);
    }

    @Test
    void embeddingTextIncludesTitleAndSection() {
        when(embeddingClient.embed(anyString())).thenReturn(new float[]{1f});
        when(embeddingClient.modelName()).thenReturn("test-model");

        service.ingestDocument("doc", "# Credit Card\n\n## Annual fee\nThe fee is $59.\n");

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(embeddingClient).embed(captor.capture());
        assertThat(captor.getValue()).contains("Credit Card").contains("Annual fee").contains("$59");
    }
}
package com.nikhila.bankassistant.embedding;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeminiEmbeddingClientTest {

    @Test
    void extractsVectorFromValidResponse() {
        Map<String, Object> response = Map.of("embedding", Map.of("values", List.of(0.5, -0.25, 1)));

        float[] vector = GeminiEmbeddingClient.extractVector(response);

        assertThat(vector).containsExactly(0.5f, -0.25f, 1f);
    }

    @Test
    void rejectsResponseWithoutEmbedding() {
        assertThatThrownBy(() -> GeminiEmbeddingClient.extractVector(Map.of("error", "oops")))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> GeminiEmbeddingClient.extractVector(null))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void failsClearlyWhenApiKeyIsMissing() {
        GeminiEmbeddingClient client = new GeminiEmbeddingClient("", "gemini-embedding-001");

        assertThatThrownBy(() -> client.embed("hello"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("GEMINI_API_KEY");
    }
}

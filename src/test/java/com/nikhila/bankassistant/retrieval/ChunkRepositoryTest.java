package com.nikhila.bankassistant.retrieval;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ChunkRepositoryTest {

    @Test
    void formatsVectorAsPgvectorLiteral() {
        assertThat(ChunkRepository.toVectorLiteral(new float[]{0.5f, 1f, -2f}))
                .isEqualTo("[0.5,1.0,-2.0]");
    }

    @Test
    void formatsEmptyVector() {
        assertThat(ChunkRepository.toVectorLiteral(new float[]{})).isEqualTo("[]");
    }
}
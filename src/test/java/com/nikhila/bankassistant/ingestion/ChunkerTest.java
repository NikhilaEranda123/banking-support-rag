package com.nikhila.bankassistant.ingestion;

import com.nikhila.bankassistant.ingestion.Chunker;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ChunkerTest {

    private final Chunker chunker = new Chunker();

    @Test
    void splitsDocumentIntoOneChunkPerSection() {
        String md = """
                # Savings Account Fees

                Intro text.

                ## Monthly fee
                The fee is $5.

                ## Minimum balance
                The minimum is $100.
                """;

        List<Chunker.Chunk> chunks = chunker.chunk("savings", md);

        assertThat(chunks).hasSize(3);
        assertThat(chunks.get(0).section()).isEqualTo("Overview");
        assertThat(chunks.get(1).section()).isEqualTo("Monthly fee");
        assertThat(chunks.get(1).content()).contains("$5");
        assertThat(chunks.get(1).docTitle()).isEqualTo("Savings Account Fees");
        assertThat(chunks.get(1).docId()).isEqualTo("savings");
    }

    @Test
    void returnsNoChunksForBlankInput() {
        assertThat(chunker.chunk("empty", "   ")).isEmpty();
        assertThat(chunker.chunk("empty", null)).isEmpty();
    }

    @Test
    void skipsSectionsWithNoText() {
        String md = "# Title\n\n## Empty section\n\n## Real section\nSome text.\n";

        List<Chunker.Chunk> chunks = chunker.chunk("doc", md);

        assertThat(chunks).hasSize(1);
        assertThat(chunks.get(0).section()).isEqualTo("Real section");
    }

    @Test
    void splitsVeryLongSectionIntoSeveralChunks() {
        String paragraph = "a".repeat(400);
        String md = "# Title\n\n## Long section\n" + (paragraph + "\n\n").repeat(10);

        List<Chunker.Chunk> chunks = chunker.chunk("doc", md);

        assertThat(chunks.size()).isGreaterThan(1);
        assertThat(chunks).allSatisfy(c -> assertThat(c.content().length()).isLessThanOrEqualTo(1600));
    }
}
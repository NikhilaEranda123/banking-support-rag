package com.nikhila.bankassistant.retrieval;

import com.nikhila.bankassistant.ingestion.Chunker;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class ChunkRepository {

    private final JdbcTemplate jdbc;

    public ChunkRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<RetrievedChunk> findNearest(float[] queryEmbedding, int limit) {
        String vector = toVectorLiteral(queryEmbedding);
        return jdbc.query(
                "SELECT id, doc_id, doc_title, section, content, "
                        + "1 - (embedding <=> ?::vector) AS similarity "
                        + "FROM faq_chunks WHERE embedding IS NOT NULL "
                        + "ORDER BY embedding <=> ?::vector LIMIT ?",
                (rs, rowNum) -> new RetrievedChunk(
                        rs.getLong("id"),
                        rs.getString("doc_id"),
                        rs.getString("doc_title"),
                        rs.getString("section"),
                        rs.getString("content"),
                        rs.getDouble("similarity")),
                vector, vector, limit);
    }

    @Transactional
    public void replaceDocument(String docId, List<Chunker.Chunk> chunks,
                                List<float[]> embeddings, String model) {
        jdbc.update("DELETE FROM faq_chunks WHERE doc_id = ?", docId);
        for (int i = 0; i < chunks.size(); i++) {
            Chunker.Chunk c = chunks.get(i);
            jdbc.update(
                    "INSERT INTO faq_chunks (doc_id, doc_title, section, content, embedding, embedding_model) "
                            + "VALUES (?, ?, ?, ?, ?::vector, ?)",
                    c.docId(), c.docTitle(), c.section(), c.content(),
                    toVectorLiteral(embeddings.get(i)), model);
        }
    }

    public long count() {
        Long n = jdbc.queryForObject("SELECT count(*) FROM faq_chunks", Long.class);
        return n == null ? 0 : n;
    }

    static String toVectorLiteral(float[] values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(values[i]);
        }
        return sb.append(']').toString();
    }
}

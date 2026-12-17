package com.nikhila.bankassistant.retrieval;

public record RetrievedChunk(
        long id,
        String docId,
        String docTitle,
        String section,
        String content,
        double similarity
) {
}

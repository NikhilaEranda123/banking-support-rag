CREATE TABLE IF NOT EXISTS faq_chunks (
                                          id              BIGSERIAL PRIMARY KEY,
                                          doc_id          VARCHAR(100) NOT NULL,
    doc_title       VARCHAR(200) NOT NULL,
    section         VARCHAR(200),
    content         TEXT NOT NULL,
    embedding       vector(3072),
    embedding_model VARCHAR(100),
    created_at      TIMESTAMP DEFAULT now()
    );
# Banking Support Assistant (RAG)

A customer-support chatbot for a **fictional bank**. It answers questions about accounts, card fees, and transfer limits using FAQ documents stored in a vector database, cites its sources, and replies "I don't know, please contact support" when nothing relevant is found.

Solo project built with Java, Spring Boot, PostgreSQL (pgvector), and the Google Gemini API. All data is fake.

> **Status: in progress.** See the table below for what works today.

## Architecture

```mermaid
flowchart LR
    subgraph Ingestion
        A["FAQ documents (Markdown)"] --> B["Chunker (one chunk per section)"]
        B --> C["EmbeddingClient (Gemini embeddings)"]
        C --> D[("PostgreSQL + pgvector")]
    end

    subgraph Query
        Q["User question"] --> R["RetrievalService"]
        R --> E["EmbeddingClient"]
        E --> S["Similarity search (top-k)"]
        S --> D
        S --> T{"Score above threshold?"}
        T -- "No" --> F["Fallback: I don't know, please contact support"]
        T -- "Yes" --> G["LLM answer with citations (planned)"]
    end
```

## Status

| Part | Status |
|---|---|
| FAQ ingestion: chunking, embeddings, pgvector storage | Done |
| Similarity search with threshold and fallback | Done |
| Unit tests (JUnit 5, Mockito) | Done for the parts above |
| LLM answers with validated citations | Planned |
| Chat endpoint | Planned |
| JWT login (Spring Security) and rate limiting | Planned |
| Integration tests, evaluation set | Planned |
| React chat page | Planned |
| Dockerfile, GitHub Actions CI/CD, live deployment | Planned |

## Design decisions

- **Chunk by section.** Each FAQ section answers one question, so chunks stay focused. Each chunk keeps its document title and section so answers can cite sources.
- **Similarity threshold.** Search always returns the nearest chunks, even when none are relevant. A minimum cosine similarity lets the system answer "I don't know" instead of guessing. The value (0.68) was chosen from measured scores. See [threshold tuning](docs/threshold-tuning.md).
- **Interfaces for external calls.** `EmbeddingClient` hides the Gemini API, so tests use mocks and run offline, and the provider can be swapped in one class.
- **Plain Spring Boot, no AI framework.** The RAG pipeline is written directly (REST calls and SQL) so every step is visible and testable.
- **Exact vector search.** With a small corpus, an exact search is fast and has no index approximation. Gemini embeddings have 3072 dimensions, above pgvector's index limit of 2000, so no index is used.

## Run it locally

Requirements: JDK 21 or newer, Docker Desktop, a free Gemini API key from Google AI Studio.

1. Start the database (it listens on port **5433** to avoid clashing with a local PostgreSQL):
   ```
   docker compose up -d
   ```
2. Set your key (PowerShell). Never commit it:
   ```powershell
   $env:GEMINI_API_KEY = "your-key"
   ```
3. Load the FAQ documents (first run only):
   ```powershell
   $env:APP_INGEST_ON_STARTUP = "true"
   .\mvnw.cmd spring-boot:run
   ```
   Stop with `Ctrl+C`, then `Remove-Item Env:APP_INGEST_ON_STARTUP`.
4. Start the app normally and try a question:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   Then open `http://localhost:8080/api/retrieve?q=late payment fee`
   (a temporary development endpoint).

## Tests

```
.\mvnw.cmd test "-Dtest=ChunkerTest,IngestionServiceTest,GeminiEmbeddingClientTest,ChunkRepositoryTest,RetrievalServiceTest"
```

## How I used AI coding tools

See [docs/ai-log.md](docs/ai-log.md) for a running log of where AI-generated code or instructions were wrong and how I caught it.
# Spring Boot RAG (Retrieval-Augmented Generation)

A Spring Boot 3 application that answers questions **grounded in your own documents**.
Documents are chunked, embedded, and stored in a vector store; at question time the most
similar chunks are retrieved and used to generate an answer with source citations.

## Description (for submission)

This project adds a complete RAG pipeline to a Spring Boot application:

1. **Ingestion** – upload a `.pdf`, `.txt`, `.md` file (or paste text). Text is extracted (Apache PDFBox for PDFs),
   split into overlapping chunks at sentence boundaries, converted to embedding vectors, and saved in a vector store.
2. **Retrieval** – the user's question is embedded and compared with every stored chunk using cosine similarity;
   the top-k chunks above a minimum score are returned.
3. **Generation** – the retrieved chunks are injected into the prompt so the answer is grounded in the documents
   (with `[1]`, `[2]` citations). The response also returns the source chunks and their similarity scores.

**Two interchangeable providers** (chosen with `rag.provider`):

| Provider | Embeddings | Answer generation | Needs API key |
|----------|-----------|-------------------|---------------|
| `local` (default) | Feature-hashing bag-of-words vectors | Extractive (best-matching sentences) | No |
| `openai` | OpenAI `text-embedding-3-small` | OpenAI `gpt-4o-mini` chat | Yes |

Every piece sits behind an interface (`EmbeddingService`, `VectorStore`, `LlmService`), so you can plug in
Ollama, pgvector, Qdrant, etc. without touching the rest of the code.

**Short GitHub description:** `A Spring Boot document Q&A app using Retrieval-Augmented Generation (RAG), vector similarity search, source citations, and optional OpenAI integration.`

For an assignment submission, use the project folder as the repository contents and include this summary:
`Built a Spring Boot RAG application that accepts PDF, TXT, and Markdown documents, extracts and chunks their text, embeds each chunk, retrieves relevant passages using cosine similarity, and answers questions with citations. It includes a browser-based demo, REST APIs, an offline mode, an optional OpenAI provider, and automated tests.`

## Architecture

```
            ┌────────────── Ingestion ──────────────┐
 file/text → DocumentTextExtractor → ChunkingService → EmbeddingService → VectorStore
            └───────────────────────────────────────┘

            ┌──────────────── Query ────────────────┐
 question  → EmbeddingService → VectorStore.search (top-k, cosine) → LlmService → answer + sources
            └───────────────────────────────────────┘
```

```
src/main/java/com/example/rag
├── RagApplication.java
├── config/RagProperties.java        # typed config (rag.*)
├── controller/                      # REST API + error handling
├── embedding/                       # Hashing (local) + OpenAI embedders
├── llm/                             # Extractive (local) + OpenAI generators
├── model/                           # DTO records
├── service/                         # Chunking, ingestion, RAG orchestration, PDF/text extraction
└── store/                           # VectorStore interface + in-memory implementation
```

## Run it

Requirements: JDK 17+ and Maven 3.8+.

```bash
mvn spring-boot:run
```

Open <http://localhost:8080> for the demo UI, or use the API below.
To run the checks before publishing, use `mvn test`.

### Use OpenAI instead (optional)

```bash
export RAG_PROVIDER=openai
export OPENAI_API_KEY=sk-...
mvn spring-boot:run
```

## API

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/documents` | Add text: `{"name":"notes","content":"..."}` |
| POST | `/api/documents/upload` | Multipart upload (`file`) – pdf/txt/md |
| GET | `/api/documents` | List ingested documents |
| DELETE | `/api/documents/{id}` | Remove a document |
| GET | `/api/search?q=...&topK=4` | Retrieval only (debug relevance) |
| POST | `/api/ask` | Full RAG: `{"question":"...","topK":4}` |

### Example

```bash
curl -X POST localhost:8080/api/documents/upload -F file=@sample-docs/spring-boot-intro.txt

curl -X POST localhost:8080/api/ask -H 'Content-Type: application/json' \
     -d '{"question":"What are the two phases of a RAG pipeline?"}'
```

Response:

```json
{
  "question": "What are the two phases of a RAG pipeline?",
  "answer": "A typical RAG pipeline has two phases. During ingestion, ...",
  "mode": "extractive",
  "sources": [{"docName":"spring-boot-intro.txt","chunkIndex":1,"score":0.41,"text":"..."}]
}
```

## Configuration (`application.yml`)

| Property | Default | Meaning |
|----------|---------|---------|
| `rag.provider` | `local` | `local` or `openai` |
| `rag.chunking.size` / `overlap` | 600 / 100 | Chunk length and overlap (characters) |
| `rag.retrieval.top-k` | 4 | Chunks passed to the generator |
| `rag.retrieval.min-score` | 0.05 | Minimum cosine similarity |

## Tests

```bash
mvn test
```

## Integrating into an existing Spring Boot app

Copy the packages `config`, `embedding`, `llm`, `model`, `service`, `store`, `controller` into your
application's base package, add the `pdfbox` dependency and the `rag:` block of `application.yml`,
and make sure `@ConfigurationPropertiesScan` (or `@EnableConfigurationProperties(RagProperties.class)`) is present.

## Limitations / next steps

- The in-memory store is lost on restart; swap in pgvector/Qdrant/Redis by implementing `VectorStore`.
- Local embeddings are lexical (keyword-based); use the `openai` provider for true semantic search.

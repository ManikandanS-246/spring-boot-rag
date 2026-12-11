package com.example.rag.service;

import com.example.rag.embedding.EmbeddingService;
import com.example.rag.model.Chunk;
import com.example.rag.model.DocumentInfo;
import com.example.rag.store.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Ingestion pipeline: split -> embed -> store. */
@Service
public class IngestionService {

    private final ChunkingService chunker;
    private final EmbeddingService embeddings;
    private final VectorStore store;

    public IngestionService(ChunkingService chunker, EmbeddingService embeddings, VectorStore store) {
        this.chunker = chunker;
        this.embeddings = embeddings;
        this.store = store;
    }

    public DocumentInfo ingest(String name, String content) {
        List<String> parts = chunker.split(content);
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("Document contains no text");
        }
        List<float[]> vectors = embeddings.embedAll(parts);
        String docId = UUID.randomUUID().toString();
        List<Chunk> chunks = new ArrayList<>();
        for (int i = 0; i < parts.size(); i++) {
            chunks.add(new Chunk(docId + "-" + i, docId, name, i, parts.get(i), vectors.get(i)));
        }
        store.addAll(chunks);
        return new DocumentInfo(docId, name, chunks.size(), content.length());
    }
}

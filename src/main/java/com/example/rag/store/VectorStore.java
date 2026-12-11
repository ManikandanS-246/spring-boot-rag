package com.example.rag.store;

import com.example.rag.model.Chunk;
import com.example.rag.model.DocumentInfo;
import com.example.rag.model.SearchResult;

import java.util.List;

public interface VectorStore {
    void addAll(List<Chunk> chunks);

    List<SearchResult> search(float[] queryEmbedding, int topK, double minScore);

    boolean deleteDocument(String docId);

    List<DocumentInfo> documents();
}

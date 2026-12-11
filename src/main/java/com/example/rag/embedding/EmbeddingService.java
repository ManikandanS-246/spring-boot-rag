package com.example.rag.embedding;

import java.util.List;

/** Turns text into L2-normalised vectors. */
public interface EmbeddingService {
    float[] embed(String text);

    default List<float[]> embedAll(List<String> texts) {
        return texts.stream().map(this::embed).toList();
    }
}

package com.example.rag.store;

import com.example.rag.model.Chunk;
import com.example.rag.model.DocumentInfo;
import com.example.rag.model.SearchResult;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/** Simple thread-safe vector store using brute-force cosine similarity. */
@Component
public class InMemoryVectorStore implements VectorStore {

    private final List<Chunk> chunks = new CopyOnWriteArrayList<>();

    @Override
    public void addAll(List<Chunk> newChunks) {
        chunks.addAll(newChunks);
    }

    @Override
    public List<SearchResult> search(float[] q, int topK, double minScore) {
        return chunks.stream()
                .map(c -> new SearchResult(c.docId(), c.docName(), c.index(), c.text(), cosine(q, c.embedding())))
                .filter(r -> r.score() >= minScore)
                .sorted(Comparator.comparingDouble(SearchResult::score).reversed())
                .limit(topK)
                .toList();
    }

    @Override
    public boolean deleteDocument(String docId) {
        return chunks.removeIf(c -> c.docId().equals(docId));
    }

    @Override
    public List<DocumentInfo> documents() {
        Map<String, int[]> stats = new LinkedHashMap<>();
        Map<String, String> names = new LinkedHashMap<>();
        for (Chunk c : chunks) {
            int[] s = stats.computeIfAbsent(c.docId(), k -> new int[2]);
            s[0]++;
            s[1] += c.text().length();
            names.putIfAbsent(c.docId(), c.docName());
        }
        return stats.entrySet().stream()
                .map(e -> new DocumentInfo(e.getKey(), names.get(e.getKey()), e.getValue()[0], e.getValue()[1]))
                .toList();
    }

    /** Vectors are L2-normalised, so cosine similarity equals the dot product. */
    static double cosine(float[] a, float[] b) {
        int n = Math.min(a.length, b.length);
        double dot = 0;
        for (int i = 0; i < n; i++) dot += a[i] * b[i];
        return dot;
    }
}

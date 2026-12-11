package com.example.rag.llm;

import com.example.rag.embedding.HashingEmbeddingService;
import com.example.rag.model.SearchResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Offline "generator": picks the sentences from the retrieved context that best overlap with the
 * question. Lets the whole RAG pipeline be demonstrated without any LLM API key.
 */
@Service
@ConditionalOnProperty(name = "rag.provider", havingValue = "local", matchIfMissing = true)
public class ExtractiveLlmService implements LlmService {

    @Override
    public String generate(String question, List<SearchResult> context) {
        if (context.isEmpty()) {
            return "I could not find anything relevant in the uploaded documents.";
        }
        Set<String> qTerms = new HashSet<>(HashingEmbeddingService.tokenize(question));
        record Scored(String sentence, double score) {}
        List<Scored> scored = new ArrayList<>();
        for (SearchResult r : context) {
            for (String s : r.text().split("(?<=[.!?])\\s+")) {
                if (s.isBlank()) continue;
                Set<String> terms = new HashSet<>(HashingEmbeddingService.tokenize(s));
                long overlap = terms.stream().filter(qTerms::contains).count();
                if (overlap > 0) {
                    scored.add(new Scored(s.trim(), overlap / Math.sqrt(terms.size() + 1) + r.score()));
                }
            }
        }
        if (scored.isEmpty()) {
            return context.get(0).text();
        }
        scored.sort(Comparator.comparingDouble(Scored::score).reversed());
        List<String> top = scored.stream().limit(3).map(Scored::sentence).distinct().toList();
        return String.join(" ", top);
    }

    @Override
    public String mode() {
        return "extractive";
    }
}

package com.example.rag.llm;

import com.example.rag.model.SearchResult;

import java.util.List;

public interface LlmService {
    String generate(String question, List<SearchResult> context);

    /** Label shown in API responses: "openai" or "extractive". */
    String mode();
}

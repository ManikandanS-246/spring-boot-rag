package com.example.rag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Settings bound from the "rag" prefix in application.yml.
 */
@ConfigurationProperties(prefix = "rag")
public record RagProperties(
        @DefaultValue("local") String provider,
        @DefaultValue Chunking chunking,
        @DefaultValue Retrieval retrieval,
        @DefaultValue OpenAi openai) {

    public record Chunking(@DefaultValue("600") int size, @DefaultValue("100") int overlap) {}

    public record Retrieval(@DefaultValue("4") int topK, @DefaultValue("0.05") double minScore) {}

    public record OpenAi(
            @DefaultValue("") String apiKey,
            @DefaultValue("https://api.openai.com/v1") String baseUrl,
            @DefaultValue("text-embedding-3-small") String embeddingModel,
            @DefaultValue("gpt-4o-mini") String chatModel) {}
}

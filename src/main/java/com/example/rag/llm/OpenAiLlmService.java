package com.example.rag.llm;

import com.example.rag.config.RagProperties;
import com.example.rag.model.SearchResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/** Answer generation through an OpenAI-compatible /chat/completions endpoint. */
@Service
@ConditionalOnProperty(name = "rag.provider", havingValue = "openai")
public class OpenAiLlmService implements LlmService {

    private static final String SYSTEM = """
            You are a helpful assistant. Answer the question using ONLY the context provided.
            If the context does not contain the answer, say you don't know.
            Cite sources like [1], [2] matching the numbered context blocks.""";

    private final RestClient client;
    private final String model;

    public OpenAiLlmService(RagProperties props) {
        var cfg = props.openai();
        this.model = cfg.chatModel();
        this.client = RestClient.builder()
                .baseUrl(cfg.baseUrl())
                .defaultHeader("Authorization", "Bearer " + cfg.apiKey())
                .build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public String generate(String question, List<SearchResult> context) {
        StringBuilder ctx = new StringBuilder();
        for (int i = 0; i < context.size(); i++) {
            ctx.append("[").append(i + 1).append("] (").append(context.get(i).docName()).append(")\n")
               .append(context.get(i).text()).append("\n\n");
        }
        String user = "Context:\n" + ctx + "Question: " + question;
        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0.2,
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM),
                        Map.of("role", "user", "content", user)));
        Map<String, Object> resp = client.post().uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        List<Map<String, Object>> choices = (List<Map<String, Object>>) resp.get("choices");
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return String.valueOf(message.get("content"));
    }

    @Override
    public String mode() {
        return "openai";
    }
}

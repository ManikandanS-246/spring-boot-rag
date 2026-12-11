package com.example.rag.embedding;

import com.example.rag.config.RagProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/** Embeddings from the OpenAI-compatible /embeddings endpoint. */
@Service
@ConditionalOnProperty(name = "rag.provider", havingValue = "openai")
public class OpenAiEmbeddingService implements EmbeddingService {

    private final RestClient client;
    private final String model;

    public OpenAiEmbeddingService(RagProperties props) {
        var cfg = props.openai();
        this.model = cfg.embeddingModel();
        this.client = RestClient.builder()
                .baseUrl(cfg.baseUrl())
                .defaultHeader("Authorization", "Bearer " + cfg.apiKey())
                .build();
    }

    @Override
    public float[] embed(String text) {
        return embedAll(List.of(text)).get(0);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<float[]> embedAll(List<String> texts) {
        Map<String, Object> body = Map.of("model", model, "input", texts);
        Map<String, Object> resp = client.post().uri("/embeddings")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        List<Map<String, Object>> data = (List<Map<String, Object>>) resp.get("data");
        return data.stream().map(d -> {
            List<Number> nums = (List<Number>) d.get("embedding");
            float[] v = new float[nums.size()];
            for (int i = 0; i < v.length; i++) v[i] = nums.get(i).floatValue();
            return HashingEmbeddingService.normalize(v);
        }).toList();
    }
}

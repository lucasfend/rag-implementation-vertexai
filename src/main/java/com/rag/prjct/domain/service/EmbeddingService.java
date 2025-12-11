package com.rag.prjct.domain.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class EmbeddingService {

    private final RestClient restClient;

    public EmbeddingService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    @Value("${spring.ai.openai.api-key}")
    private String embeddingKey;

    @Value("${spring.ai.openai.url}")
    private String embeddingUrl;

    @Value("${spring.ai.openai.embedding.options.model}")
    private String embeddingModel;

    public List<Double> getEmbedding(String text) {
        var requestBody = Map.of("input", text, "model", embeddingModel);

        var response = restClient.post()
                .uri(embeddingUrl)
                .header("Authorization", "Bearer " + embeddingKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");

        return (List<Double>) data.get(0).get("embedding");
    }
}

package com.rag.prjct.config;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.google.cloud.vertexai.VertexAI;
import com.google.cloud.vertexai.api.GenerationConfig;
import com.google.cloud.vertexai.generativeai.GenerativeModel;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class GeminiConfig {

    @Value("${google.cloud.project-id}")
    private String PROJECT_ID;

    @Value("${google.cloud.location}")
    private String LOCATION;

    @Value("${google.cloud.model}")
    private String MODEL;

    @Bean
    public VertexAI vertexAI() throws IOException {
        return new VertexAI(PROJECT_ID, LOCATION);
    }

    @Bean
    public GenerativeModel generativeModel(VertexAI vertexAI) {

        GenerationConfig config = GenerationConfig.newBuilder()
                .setTemperature(0.7f)
                .setMaxOutputTokens(5000)
                .setTopK(40)
                .setTopP(0.95f)
                .build();

        return new GenerativeModel(MODEL, vertexAI).withGenerationConfig(config);
    }
}

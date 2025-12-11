package com.rag.prjct.domain.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.google.cloud.vertexai.api.GenerateContentResponse;
import com.google.cloud.vertexai.generativeai.GenerativeModel;
import com.google.cloud.vertexai.generativeai.ResponseHandler;
import com.rag.prjct.domain.entity.DocumentChunk;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayloadService {

    private final GenerativeModel generativeModel;

    private final VectorSearchService vectorSearchService;

    private final EmbeddingService embeddingService;

    public String getAnswer(String question) throws Exception {
        log.info("Currently on PayloadService.getAnswer - Generating response to question: {}", question);

        List<Double> vectorizedQuestion = embeddingService.getEmbedding(question);
        List<DocumentChunk> similarChunksFound = vectorSearchService.findSimilarChunks(vectorizedQuestion);

        // only for log purposes
        if (similarChunksFound.isEmpty()) {
            log.warn("No similar chunks found for question: {}", question);
        } else {
            log.info("Found {} similar chunks.", similarChunksFound.size());
            similarChunksFound.forEach(
                    chunk -> log.debug("Found Chunk - Subject: {}, Id: {}", chunk.getSubject(), chunk.getId()));
        }

        String contextText = similarChunksFound.stream()
                .map(chunk -> "[Subject: " + chunk.getSubject() + "] " + chunk.getDocument())
                .collect(Collectors.joining("\n---\n"));

        log.debug("Context got to send to LLM:\n{}", contextText);

        String sendToLLM = String.format(
                """
                        You are a university tutor helper. Use the provided context to answer the student's question. You're able to judge if the CONTEXT given to you is relevant to answer the QUESTION. If that aint, you must reply that dont have the propper information.

                        CONTEXT:
                        %s

                        QUESTION:
                        %s
                        """,
                contextText, question);

        GenerateContentResponse response = generativeModel.generateContent(sendToLLM);
        String finalAnswer = ResponseHandler.getText(response);

        log.debug("LLM Response: {}", finalAnswer);

        return finalAnswer;
    }
}

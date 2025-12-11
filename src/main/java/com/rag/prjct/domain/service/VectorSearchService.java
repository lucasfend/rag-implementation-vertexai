package com.rag.prjct.domain.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.bson.Document;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.aggregation.Aggregation;

import com.rag.prjct.domain.entity.DocumentChunk;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class VectorSearchService {
    private final MongoTemplate mongoTemplate;

    private static final double MIN_RELEVANCE_SCORE = 0.73;

    public List<DocumentChunk> findSimilarChunks(List<Double> queryVector) {
        log.info("Starting Vector Search for query vector size: {}", queryVector.size());

        Document vectorSearchStage = new Document("$vectorSearch",
                new Document("index", "vector_index")
                        .append("path", "embedding")
                        .append("queryVector", queryVector)
                        .append("numCandidates", 100)
                        .append("limit", 10));

        Document projectStage = new Document("$project",
                new Document("_id", 0)
                        .append("document", 1)
                        .append("subject", 1)
                        .append("score", new Document("$meta", "vectorSearchScore")));

        Aggregation aggregation = Aggregation.newAggregation(
                context -> vectorSearchStage,
                context -> projectStage);

        List<DocumentChunk> rawResults = mongoTemplate.aggregate(aggregation, "document_chunk", DocumentChunk.class)
                .getMappedResults();

        return rawResults.stream()
                .peek(chunk -> log.info("Found Chunk: '{}' | Score: {}", chunk.getSubject(), chunk.getScore()))
                .filter(chunk -> chunk.getScore() != null && chunk.getScore() >= MIN_RELEVANCE_SCORE)
                .limit(5)
                .collect(Collectors.toList());
    }
}

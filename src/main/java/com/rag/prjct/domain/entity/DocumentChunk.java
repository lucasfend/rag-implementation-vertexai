package com.rag.prjct.domain.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Document(collection = "document_chunk")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DocumentChunk {

    @Id
    private String id;

    private Double score;

    private String originalDocId;
    private String document;
    private String subject;
    private String tutor;
    private List<Double> embedding;

    private Integer chunkIndex;
    private Integer totalChunks;
}

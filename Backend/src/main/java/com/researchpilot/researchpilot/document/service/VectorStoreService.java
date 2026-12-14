package com.researchpilot.researchpilot.document.service;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.researchpilot.researchpilot.document.entity.DocumentChunk;

@Service
public class VectorStoreService {
    private final VectorStore vectorStore;
    public VectorStoreService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void storeChunks(com.researchpilot.researchpilot.document.entity.ResearchDocument document, List<DocumentChunk> chunks) {
        List<org.springframework.ai.document.Document> documents = chunks.stream()
            .map(chunk -> {
                Map<String, Object> metadata = Map.of(
                    "documentId", document.getId(),
                    "userId", document.getUser().getId(),
                    "chunkIndex", chunk.getChunkIndex(),
                    "filename", document.getFilename()
                );
                return new org.springframework.ai.document.Document(chunk.getContent(), metadata);
            }).toList();
        vectorStore.add(documents);
    }
    public List<Document> searchSimilarChunks(Long userId, String query) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(5)
                .similarityThreshold(0.0)
                .filterExpression("userId == " + userId)
                .build();
        return vectorStore.similaritySearch(searchRequest);
    }
}
package com.researchpilot.researchpilot.document.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.researchpilot.researchpilot.document.entity.DocumentChunk;

public interface DocumentChunkRepository
        extends JpaRepository<DocumentChunk, Long> {
    List<DocumentChunk> findAllByDocumentIdOrderByChunkIndexAsc(Long documentId);
}
package com.researchpilot.researchpilot.document.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.researchpilot.researchpilot.document.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findAllByUserId(Long userId);
    Optional<Document> findByIdAndUserId(Long id, Long userId);
}
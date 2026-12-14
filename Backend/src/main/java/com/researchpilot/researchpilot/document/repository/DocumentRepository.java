package com.researchpilot.researchpilot.document.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.researchpilot.researchpilot.document.entity.ResearchDocument;

public interface DocumentRepository extends JpaRepository<ResearchDocument, Long> {
    List<ResearchDocument> findAllByUserId(Long userId);
    Optional<ResearchDocument> findByIdAndUserId(Long id, Long userId);
}
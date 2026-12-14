package com.researchpilot.researchpilot.document.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.researchpilot.researchpilot.auth.entity.User;
import com.researchpilot.researchpilot.auth.respository.UserRepository;
import com.researchpilot.researchpilot.document.dto.DocumentUploadResponse;
import com.researchpilot.researchpilot.document.service.DocumentService;
import com.researchpilot.researchpilot.document.service.VectorStoreService;
import com.researchpilot.researchpilot.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;
    private final VectorStoreService vectorStoreService;
    private final UserRepository userRepository;
    public DocumentController(DocumentService documentService, VectorStoreService vectorStoreService, UserRepository userRepository) {
        this.documentService = documentService;
        this.vectorStoreService = vectorStoreService;
        this.userRepository = userRepository;
    }
    @PostMapping("/upload")
    public ResponseEntity<DocumentUploadResponse> uploadDocument(Authentication authentication, @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(documentService.uploadDocument(authentication.getName(), file));
    }
    @GetMapping("/search")
    public ResponseEntity<List<Document>> search(Authentication authentication, @RequestParam String query) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(vectorStoreService.searchSimilarChunks(user.getId(), query));
    }
}

package com.researchpilot.researchpilot.document.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.researchpilot.researchpilot.auth.entity.User;
import com.researchpilot.researchpilot.auth.respository.UserRepository;
import com.researchpilot.researchpilot.conversation.repository.ConversationRepository;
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
    private final ConversationRepository conversationRepository;
    public DocumentController(DocumentService documentService, VectorStoreService vectorStoreService, UserRepository userRepository, ConversationRepository conversationRepository) {
        this.documentService = documentService;
        this.vectorStoreService = vectorStoreService;
        this.userRepository = userRepository;
        this.conversationRepository = conversationRepository;;
    }
    @PostMapping("/upload")
    public ResponseEntity<DocumentUploadResponse> uploadDocument(Authentication authentication, @RequestParam("file") MultipartFile file, @RequestParam("conversationId") Long conversationId) throws IOException {
        return ResponseEntity.ok(documentService.uploadDocument(authentication.getName(), file, conversationId));
    }
    @GetMapping("/search")
    public ResponseEntity<String> search(Authentication authentication, @RequestParam String query, @RequestParam Long conversationId) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        conversationRepository.findByIdAndUserId(conversationId, user.getId())
        .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        List<Document> documents = vectorStoreService.searchSimilarChunks(user.getId(), query, conversationId);
        String context = vectorStoreService.buildContext(documents);
        return ResponseEntity.ok(context);
    }
}

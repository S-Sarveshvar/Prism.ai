package com.researchpilot.researchpilot.conversation.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.researchpilot.researchpilot.conversation.dto.CreateConversationRequest;
import com.researchpilot.researchpilot.conversation.dto.MessageResponse;
import com.researchpilot.researchpilot.conversation.dto.SendMessageRequest;
import com.researchpilot.researchpilot.conversation.dto.SendMessageResponse;
import com.researchpilot.researchpilot.conversation.dto.ConversationResponse;
import com.researchpilot.researchpilot.conversation.service.ResearchConversationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController 
@RequestMapping("/api/conversation")
public class ConversationController {
    ResearchConversationService researchConversationService;
    public ConversationController(ResearchConversationService researchConversationService) {
        this.researchConversationService = researchConversationService;
    }
    // Create conversation
    @PostMapping
    public ResponseEntity<ConversationResponse> createConversation(Authentication authentication, @Valid @RequestBody(required = false) CreateConversationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(researchConversationService.createConversation(authentication.getName(), request));
    }
    // List conversations
    @GetMapping
    public ResponseEntity<List<ConversationResponse>> getConversations(Authentication authentication) {
        return ResponseEntity.ok(
            researchConversationService.getConversations(authentication.getName())
        );
    }
    // Send message
    @PostMapping("/{conversationId}/messages")
    public ResponseEntity<SendMessageResponse> sendMessage(Authentication authentication,@PathVariable Long conversationId, @Valid @RequestBody SendMessageRequest request) {
        return ResponseEntity.ok(
            researchConversationService.sendMessage(authentication.getName(), conversationId, request)
        );
    }
    // Retrieve conversation history
    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<List<MessageResponse>> getMessages(Authentication authentication, @PathVariable Long conversationId) {
        return ResponseEntity.ok(
            researchConversationService.getMessages(authentication.getName(), conversationId)
        );
    }
    // Delete conversation
    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> deleteConversation(Authentication authentication, @PathVariable Long conversationId) {
        researchConversationService.deleteConversation(authentication.getName(), conversationId);
        return ResponseEntity.noContent().build();
    }
}
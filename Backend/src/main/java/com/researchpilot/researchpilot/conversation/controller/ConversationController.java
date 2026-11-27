package com.researchpilot.researchpilot.conversation.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.researchpilot.researchpilot.conversation.dto.ConversationRequest;
import com.researchpilot.researchpilot.conversation.dto.ConversationResponse;
import com.researchpilot.researchpilot.conversation.service.ConversationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController 
@RequestMapping("/api")
public class ConversationController {
    ConversationService conversationService;
    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    } 
    @PostMapping("/conversation")
    public ResponseEntity<ConversationResponse> conversation(@RequestBody ConversationRequest request) {
        ConversationResponse conversationResponse = conversationService.generateContent(request);
        return ResponseEntity.ok(conversationResponse);
    }
}

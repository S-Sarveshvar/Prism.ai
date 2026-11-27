package com.researchpilot.researchpilot.conversation.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.stereotype.Service;

import com.researchpilot.researchpilot.conversation.dto.ConversationRequest;
import com.researchpilot.researchpilot.conversation.dto.ConversationResponse;
import com.researchpilot.researchpilot.exception.GeminiServiceException;

@Service 
public class ConversationService {
    ChatClient chatClient;
    ConversationResponse conversationResponse;
    ConversationService(GoogleGenAiChatModel googleGenAiChatModel) {
        this.chatClient = ChatClient.create(googleGenAiChatModel);

    }
    public ConversationResponse generateContent(ConversationRequest conversationRequest) {
        String query = conversationRequest.getQuery();
        try {
            ChatResponse chatResponse = chatClient.prompt(query).call().chatResponse();
            String response = chatResponse.getResult().getOutput().getText();
            conversationResponse = new ConversationResponse(query, response);
            return conversationResponse;
        }
        catch(Exception e) {
            throw new GeminiServiceException("Unable to generate a response from Gemini", e);
        }
    }
}

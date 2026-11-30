package com.researchpilot.researchpilot.conversation.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.stereotype.Service;

import com.researchpilot.researchpilot.conversation.dto.MessageResponse;
import com.researchpilot.researchpilot.conversation.entity.MessageRole;
import com.researchpilot.researchpilot.exception.GeminiServiceException;

@Service 
public class ConversationService {
    ChatClient chatClient;
    ConversationService(GoogleGenAiChatModel googleGenAiChatModel) {
        this.chatClient = ChatClient.create(googleGenAiChatModel);
    }
    public MessageResponse generateContent(List<org.springframework.ai.chat.messages.Message> history) {
        try {
            ChatResponse chatResponse = chatClient.prompt().messages(history).call().chatResponse();
            String response = chatResponse.getResult().getOutput().getText();
            MessageResponse messageResponse = new MessageResponse();
            messageResponse.setRole(MessageRole.ASSISTANT);
            messageResponse.setContent(response);
            messageResponse.setCreatedAt(LocalDateTime.now());
            return messageResponse;
        }
        catch(Exception e) {
            throw new GeminiServiceException("Unable to generate a response from Gemini", e);
        }
    }
}

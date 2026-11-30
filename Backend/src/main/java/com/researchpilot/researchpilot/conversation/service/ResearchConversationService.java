package com.researchpilot.researchpilot.conversation.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.stereotype.Service;

import com.researchpilot.researchpilot.auth.entity.User;
import com.researchpilot.researchpilot.auth.respository.UserRepository;
import com.researchpilot.researchpilot.conversation.dto.ConversationResponse;
import com.researchpilot.researchpilot.conversation.dto.CreateConversationRequest;
import com.researchpilot.researchpilot.conversation.dto.MessageResponse;
import com.researchpilot.researchpilot.conversation.dto.SendMessageRequest;
import com.researchpilot.researchpilot.conversation.dto.SendMessageResponse;
import com.researchpilot.researchpilot.conversation.entity.Conversation;
import com.researchpilot.researchpilot.conversation.entity.Message;
import com.researchpilot.researchpilot.conversation.entity.MessageRole;
import com.researchpilot.researchpilot.conversation.repository.ConversationRepository;
import com.researchpilot.researchpilot.conversation.repository.MessageRepository;
import com.researchpilot.researchpilot.exception.ResourceNotFoundException;

import jakarta.transaction.Transactional;

@Service 
public class ResearchConversationService {
    UserRepository userRepository;
    ConversationRepository conversationRepository;
    MessageRepository messageRepository;
    ConversationService geminiService;
    public ResearchConversationService(UserRepository userRepository, ConversationRepository conversationRepository, MessageRepository messageRepository, ConversationService geminiService) {
        this.userRepository = userRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.geminiService = geminiService;
    }
    // Create a new conversation
    @Transactional 
    public ConversationResponse createConversation(String email, CreateConversationRequest request) {
        User user = getUser(email);
        String title = request.getTitle();
        if (title == null || title.isBlank()) {
            title = "New conversation";
        }
        Conversation conversation = new Conversation();
        conversation.setUser(user);
        conversation.setTitle(title.trim());
        Conversation saved = conversationRepository.save(conversation);
        return mapConversation(saved);
    }
    // List conversations belonging to the logged-in user
    @Transactional
    public List<ConversationResponse> getConversations(String email) {
        User user = getUser(email);
        return conversationRepository
                .findAllByUserIdOrderByUpdatedAtDesc(user.getId())
                .stream()
                .map(this::mapConversation)
                .toList();
    }
    // Send a message and save both user and Gemini messages
    public SendMessageResponse sendMessage(String email, Long conversationId, SendMessageRequest request) {
        User user = getUser(email);
        Conversation conversation = getOwnedConversation(conversationId, user.getId());
        String query = request.getContent().trim();
        // 1. Fetch previous messages BEFORE saving current question
        List<Message> previousMessages = messageRepository.findAllByConversationIdOrderByCreatedAtAsc(
            conversation.getId()
        );
        // 2. Prepare chat history for Gemini
        List<org.springframework.ai.chat.messages.Message> chatHistory =
                new ArrayList<>();
        chatHistory.add(new SystemMessage(
                "You are ResearchPilot, a helpful AI research assistant. " +
                "Use previous messages to understand follow-up questions " +
                "and maintain conversation context."
        ));
        // 3. Convert database messages into Spring AI messages
        for (Message message : previousMessages) {
            if (message.getRole() == MessageRole.USER) {
                chatHistory.add(new UserMessage(message.getContent()));
            }
            else if (message.getRole() == MessageRole.ASSISTANT) {
                chatHistory.add(new AssistantMessage(message.getContent()));
            }
        }
        // 4. Save current user message
        Message userMessage = new Message();
        userMessage.setConversation(conversation);
        userMessage.setRole(MessageRole.USER);
        userMessage.setContent(query);
        Message savedUserMessage = messageRepository.save(userMessage);
        // 5. Add current question to Gemini context
        chatHistory.add(new UserMessage(query));
        // 6. Generate Gemini response
        MessageResponse answer = geminiService.generateContent(chatHistory);
        // 7. Save assistant response
        Message assistantMessage = new Message();
        assistantMessage.setConversation(conversation);
        assistantMessage.setRole(MessageRole.ASSISTANT);
        assistantMessage.setContent(answer.getContent());
        Message savedAssistantMessage = messageRepository.save(assistantMessage);
        // 8. Update conversation title
        if ("New conversation".equals(conversation.getTitle())) {
            conversation.setTitle(
                query.substring(0, Math.min(query.length(), 60))
            );
        }
        // 9. Update timestamp
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);
        return new SendMessageResponse(mapMessage(savedUserMessage),mapMessage(savedAssistantMessage));
    }
    // Retrieve messages from a conversation
    @Transactional
    public List<MessageResponse> getMessages(String email, Long conversationId) {
        User user = getUser(email);
        Conversation conversation = getOwnedConversation(conversationId, user.getId());
        return messageRepository.findAllByConversationIdOrderByCreatedAtAsc(conversation.getId())
            .stream().map(this::mapMessage).toList();
    }

    // Delete a conversation and its messages
    @Transactional
    public void deleteConversation(String email, Long conversationId) {
        User user = getUser(email);
        Conversation conversation = getOwnedConversation(conversationId, user.getId());
        conversationRepository.delete(conversation);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() ->
                new ResourceNotFoundException("User not found")
            );
    }

    private Conversation getOwnedConversation(Long conversationId, Long userId) {
        return conversationRepository.findByIdAndUserId(conversationId, userId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Conversation not found")
            );
    }

    private ConversationResponse mapConversation(Conversation conversation) {
        return new ConversationResponse(
            conversation.getId(),
            conversation.getTitle(),
            conversation.getCreatedAt(),
            conversation.getUpdatedAt()
        );
    }

    private MessageResponse mapMessage(Message message) {
        return new MessageResponse(
            message.getId(),
            message.getRole(),
            message.getContent(),
            message.getCreatedAt()
        );
    }
}

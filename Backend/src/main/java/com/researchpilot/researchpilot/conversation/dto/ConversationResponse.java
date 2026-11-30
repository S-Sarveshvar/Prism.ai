package com.researchpilot.researchpilot.conversation.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class ConversationResponse {
    Long id;
    String title;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}

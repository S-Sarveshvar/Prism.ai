package com.researchpilot.researchpilot.conversation.dto;

import java.time.LocalDateTime;

import com.researchpilot.researchpilot.conversation.entity.MessageRole;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class MessageResponse {
    Long id;
    MessageRole role;
    String content;
    LocalDateTime createdAt;
}


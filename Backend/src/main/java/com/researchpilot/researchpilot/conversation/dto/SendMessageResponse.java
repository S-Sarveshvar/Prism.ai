package com.researchpilot.researchpilot.conversation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor 
@NoArgsConstructor 
public class SendMessageResponse {
    MessageResponse userMessage;
    MessageResponse assistantMessage;
}

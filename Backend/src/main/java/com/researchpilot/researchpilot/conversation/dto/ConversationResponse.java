package com.researchpilot.researchpilot.conversation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class ConversationResponse {
    String question;
    String answer;
}

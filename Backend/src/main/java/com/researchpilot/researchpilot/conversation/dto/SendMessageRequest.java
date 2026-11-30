package com.researchpilot.researchpilot.conversation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor  
public class SendMessageRequest {
    @NotBlank(message = "Message cannot be empty")
    String content;
}

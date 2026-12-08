package com.researchpilot.researchpilot.document.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class DocumentUploadResponse {
    private Long id;
    private String filename;
    private String message;
}

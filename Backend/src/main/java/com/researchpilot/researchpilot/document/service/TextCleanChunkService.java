package com.researchpilot.researchpilot.document.service;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Service;


@Service 
public class TextCleanChunkService {
    private final TokenTextSplitter tokenTextSplitter;

    public TextCleanChunkService() {
        this.tokenTextSplitter = TokenTextSplitter.builder()
                .withChunkSize(300)              // Target max tokens per chunk (~1,200 chars)
                .withMinChunkSizeChars(200)      // Minimum characters before looking for a sentence break
                .withMinChunkLengthToEmbed(20)   // Ignore tiny chunks shorter than 20 chars
                .withMaxNumChunks(5000)          // Safety cap per document
                .withKeepSeparator(true)         // Keeps punctuation (., ?, !) at the end of sentences
                .build();
    }
    public String cleanText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("PDF contains no readable text");
        }
        return text
                .replace("\u0000", "")
                .replaceAll("[\\t\\x0B\\f\\r]+", " ")
                .replaceAll(" +", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
    public List<String> createChunks(String cleanedText) {
        if (cleanedText == null || cleanedText.isBlank()) {
            return List.of();
        }
        // 1. Wrap raw text in Spring AI's Document (NOT ResearchDocument)
        Document rawDoc = new Document(cleanedText);
        // 2. Split into token-aligned Spring AI Document chunks
        List<Document> splitDocs = tokenTextSplitter.apply(List.of(rawDoc));
        // 3. Extract the clean text strings
        return splitDocs.stream().map(Document::getText).toList();
    }
}

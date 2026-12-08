package com.researchpilot.researchpilot.document.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.researchpilot.researchpilot.auth.entity.User;
import com.researchpilot.researchpilot.auth.respository.UserRepository;
import com.researchpilot.researchpilot.document.dto.DocumentUploadResponse;
import com.researchpilot.researchpilot.document.entity.Document;
import com.researchpilot.researchpilot.document.entity.DocumentChunk;
import com.researchpilot.researchpilot.document.repository.DocumentChunkRepository;
import com.researchpilot.researchpilot.document.repository.DocumentRepository;
import com.researchpilot.researchpilot.exception.ResourceNotFoundException;


@Service
public class DocumentService {
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final PdfExtractionService pdfExtractionService;
    private final TextCleanChunkService textCleanChunkService;
    private final DocumentChunkRepository documentChunkRepository;
    public DocumentService(DocumentRepository documentRepository, UserRepository userRepository, PdfExtractionService pdfExtractionService, TextCleanChunkService textCleanChunkService, DocumentChunkRepository documentChunkRepository) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.pdfExtractionService = pdfExtractionService;
        this.textCleanChunkService = textCleanChunkService;
        this.documentChunkRepository = documentChunkRepository;
    }
    public Document saveDocument(String email, MultipartFile file) throws IOException {
        if(file == null || file.isEmpty()) throw new RuntimeException("File not found");
        String fileName = file.getOriginalFilename();
        if(fileName == null) {
            throw new RuntimeException("Invalid file");
        }
        String extension = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf(".")) : ".pdf";
        String id = UUID.randomUUID() + extension;
        Path path = Paths.get("uploads/documents", id);  
        Files.createDirectories(path.getParent());
        Files.copy(file.getInputStream(), path);

        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Document document = new Document();
        document.setFilename(fileName);
        document.setFilePath(path.toString());
        document.setUser(user);
        String text = pdfExtractionService.extractText(file);
        String cleanedText = textCleanChunkService.cleanText(text);
        List<String> chunks = textCleanChunkService.createChunks(cleanedText);
        Document savedDocument = documentRepository.save(document);
        List<DocumentChunk> documentChunks = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = new DocumentChunk();
            chunk.setDocument(savedDocument);
            chunk.setChunkIndex(i);
            chunk.setContent(chunks.get(i));
            documentChunks.add(chunk);
        }
        // Save all chunks
        documentChunkRepository.saveAll(documentChunks);
        return savedDocument;
    }
    public DocumentUploadResponse uploadDocument(String email, MultipartFile file) throws IOException {
        Document document = saveDocument(email, file);
        return new DocumentUploadResponse(document.getId(), document.getFilename(), "PDF uploaded successfully");
    }
}

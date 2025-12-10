package com.cimba.summarizer.service;

import com.cimba.summarizer.dto.SummaryResponse;
import com.cimba.summarizer.model.Document;
import com.cimba.summarizer.repository.DocumentRepository;
import com.cimba.summarizer.util.TextChunker;
import com.cimba.summarizer.util.TextExtractor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Service for processing documents and generating summaries.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {
    
    private final TextExtractor textExtractor;
    private final TextChunker textChunker;
    private final OpenAIService openAIService;
    private final DocumentRepository documentRepository;
    
    /**
     * Processes an uploaded document and generates summaries.
     * 
     * @param file The uploaded file
     * @return Summary response with section summaries and final summary
     */
    @Transactional
    public SummaryResponse processDocument(MultipartFile file) {
        log.info("Processing document: {}", file.getOriginalFilename());
        
        try {
            // Step 1: Extract text
            log.debug("Extracting text from file...");
            String extractedText = textExtractor.extractText(file);
            
            if (extractedText == null || extractedText.trim().isEmpty()) {
                throw new IllegalArgumentException("The uploaded file appears to be empty or contains no extractable text.");
            }
            
            // Step 2: Generate text hash for deduplication
            String textHash = generateTextHash(extractedText);
            
            // Step 3: Check if document already exists
            Document existingDocument = documentRepository.findByTextHash(textHash)
                .orElse(null);
            
            if (existingDocument != null) {
                log.info("Document with same content already exists: {}", existingDocument.getId());
                // In a real scenario, you might return cached summaries
                // For now, we'll process it again
            }
            
            // Step 4: Save document metadata
            Document document = Document.builder()
                .filename(file.getOriginalFilename())
                .size(file.getSize())
                .mimeType(file.getContentType())
                .textHash(textHash)
                .build();
            
            document = documentRepository.save(document);
            log.info("Saved document metadata with ID: {}", document.getId());
            
            // Step 5: Chunk the text
            log.debug("Chunking text into sections...");
            List<String> chunks = textChunker.chunkText(extractedText);
            log.info("Text chunked into {} sections", chunks.size());
            
            // Step 6: Summarize each chunk
            log.debug("Summarizing sections...");
            List<SummaryResponse.SectionSummary> sectionSummaries = new ArrayList<>();
            
            for (int i = 0; i < chunks.size(); i++) {
                log.debug("Summarizing section {}/{}", i + 1, chunks.size());
                String summary = openAIService.summarizeChunk(chunks.get(i), false);
                
                sectionSummaries.add(SummaryResponse.SectionSummary.builder()
                    .id(i + 1)
                    .summary(summary)
                    .build());
            }
            
            // Step 7: Generate final overall summary
            log.debug("Generating final overall summary...");
            String combinedSummaries = combineSectionSummaries(sectionSummaries);
            String finalSummary = openAIService.summarizeChunk(combinedSummaries, true);
            
            log.info("Document processing completed successfully");
            
            return SummaryResponse.builder()
                .sections(sectionSummaries)
                .finalSummary(finalSummary)
                .build();
            
        } catch (Exception e) {
            log.error("Error processing document: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process document: " + e.getMessage(), e);
        }
    }
    
    /**
     * Generates SHA-256 hash of the text content for deduplication.
     */
    private String generateTextHash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
    
    /**
     * Combines section summaries into a single text for final summary generation.
     */
    private String combineSectionSummaries(List<SummaryResponse.SectionSummary> sections) {
        StringBuilder combined = new StringBuilder();
        
        for (SummaryResponse.SectionSummary section : sections) {
            combined.append("Section ").append(section.getId()).append(":\n");
            combined.append(section.getSummary()).append("\n\n");
        }
        
        return combined.toString().trim();
    }
}




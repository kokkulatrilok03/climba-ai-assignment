package com.cimba.summarizer.controller;

import com.cimba.summarizer.dto.ErrorResponse;
import com.cimba.summarizer.dto.SummaryResponse;
import com.cimba.summarizer.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * REST controller for document upload and summarization.
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "${spring.web.cors.allowed-origins}")
public class DocumentController {
    
    private final DocumentService documentService;
    
    private static final long MAX_FILE_SIZE = 25 * 1024 * 1024; // 25MB in bytes
    private static final String PDF_MIME_TYPE = "application/pdf";
    private static final String TXT_MIME_TYPE = "text/plain";
    
    /**
     * Uploads and processes a document file (PDF or TXT).
     * 
     * @param file The uploaded file
     * @return Summary response with section summaries and final summary
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadDocument(@RequestParam("file") MultipartFile file) {
        log.info("Received file upload request: {}", file.getOriginalFilename());
        
        try {
            // Validate file
            validateFile(file);
            
            // Process document
            SummaryResponse response = documentService.processDocument(file);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("Invalid file upload: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(ErrorResponse.builder()
                    .timestamp(LocalDateTime.now())
                    .status(HttpStatus.BAD_REQUEST.value())
                    .error("Bad Request")
                    .message(e.getMessage())
                    .path("/api/upload")
                    .build());
            
        } catch (Exception e) {
            log.error("Error processing file upload: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.builder()
                    .timestamp(LocalDateTime.now())
                    .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .error("Internal Server Error")
                    .message("Failed to process document: " + e.getMessage())
                    .path("/api/upload")
                    .build());
        }
    }
    
    /**
     * Validates the uploaded file.
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required and cannot be empty.");
        }
        
        // Check file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                String.format("File size (%d bytes) exceeds maximum allowed size of 25MB.", file.getSize())
            );
        }
        
        // Check file type
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();
        
        boolean isValidType = PDF_MIME_TYPE.equals(contentType) 
            || TXT_MIME_TYPE.equals(contentType)
            || (filename != null && (
                filename.toLowerCase().endsWith(".pdf") 
                || filename.toLowerCase().endsWith(".txt")
            ));
        
        if (!isValidType) {
            throw new IllegalArgumentException(
                "Invalid file type. Only PDF and TXT files are supported."
            );
        }
    }
}




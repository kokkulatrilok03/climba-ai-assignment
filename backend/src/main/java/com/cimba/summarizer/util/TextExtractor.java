package com.cimba.summarizer.util;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Utility class for extracting text content from PDF and TXT files.
 */
@Component
public class TextExtractor {
    
    private static final String PDF_MIME_TYPE = "application/pdf";
    private static final String TXT_MIME_TYPE = "text/plain";
    
    /**
     * Extracts text content from a multipart file (PDF or TXT).
     * 
     * @param file The uploaded file
     * @return Extracted text content
     * @throws IOException If file reading fails
     * @throws IllegalArgumentException If file type is not supported
     */
    public String extractText(MultipartFile file) throws IOException {
        String mimeType = file.getContentType();
        
        if (PDF_MIME_TYPE.equals(mimeType)) {
            return extractFromPdf(file);
        } else if (TXT_MIME_TYPE.equals(mimeType) || file.getOriginalFilename().toLowerCase().endsWith(".txt")) {
            return extractFromTxt(file);
        } else {
            throw new IllegalArgumentException("Unsupported file type: " + mimeType + ". Only PDF and TXT files are supported.");
        }
    }
    
    /**
     * Extracts text from a PDF file using Apache PDFBox.
     */
    private String extractFromPdf(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream();
             PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {
            
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(document.getNumberOfPages());
            
            return stripper.getText(document);
        }
    }
    
    /**
     * Extracts text from a TXT file by reading the input stream.
     */
    private String extractFromTxt(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}


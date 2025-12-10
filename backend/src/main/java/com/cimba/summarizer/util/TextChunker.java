package com.cimba.summarizer.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Utility class for chunking text into token-sized chunks while maintaining
 * paragraph integrity and sentence boundaries.
 * 
 * Assumptions:
 * - ~4 characters per token (conservative estimate)
 * - Max chunk size: ~4000 tokens (~16,000 characters)
 * - Overlap: 150-200 tokens (~600-800 characters)
 */
@Component
public class TextChunker {
    
    private static final int MAX_CHUNK_SIZE = 16000; // ~4000 tokens
    private static final int OVERLAP_SIZE = 700; // ~175 tokens (middle of 150-200 range)
    private static final Pattern PARAGRAPH_PATTERN = Pattern.compile("\\n\\s*\\n");
    private static final Pattern SENTENCE_PATTERN = Pattern.compile("(?<=[.!?])\\s+");
    
    /**
     * Chunks text into smaller pieces while maintaining paragraph and sentence integrity.
     * 
     * @param text The full text to chunk
     * @return List of text chunks
     */
    public List<String> chunkText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return List.of();
        }
        
        // If text is smaller than max chunk size, return as single chunk
        if (text.length() <= MAX_CHUNK_SIZE) {
            return List.of(text.trim());
        }
        
        List<String> chunks = new ArrayList<>();
        String[] paragraphs = PARAGRAPH_PATTERN.split(text);
        
        StringBuilder currentChunk = new StringBuilder();
        int currentSize = 0;
        
        for (String paragraph : paragraphs) {
            paragraph = paragraph.trim();
            if (paragraph.isEmpty()) {
                continue;
            }
            
            int paragraphSize = paragraph.length();
            
            // If paragraph itself is larger than max chunk, split by sentences
            if (paragraphSize > MAX_CHUNK_SIZE) {
                // Save current chunk if it has content
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                    currentChunk = new StringBuilder();
                    currentSize = 0;
                }
                
                // Split large paragraph by sentences
                List<String> sentenceChunks = splitLargeParagraph(paragraph);
                chunks.addAll(sentenceChunks);
                continue;
            }
            
            // Check if adding this paragraph would exceed max size
            if (currentSize + paragraphSize + 2 > MAX_CHUNK_SIZE) {
                // Save current chunk
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                }
                
                // Start new chunk with overlap from previous chunk
                String overlap = getOverlap(currentChunk.toString());
                currentChunk = new StringBuilder(overlap);
                currentSize = overlap.length();
            }
            
            // Add paragraph to current chunk
            if (currentChunk.length() > 0) {
                currentChunk.append("\n\n");
            }
            currentChunk.append(paragraph);
            currentSize = currentChunk.length();
        }
        
        // Add final chunk if it has content
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }
        
        return chunks;
    }
    
    /**
     * Splits a large paragraph by sentences while respecting max chunk size.
     */
    private List<String> splitLargeParagraph(String paragraph) {
        List<String> chunks = new ArrayList<>();
        String[] sentences = SENTENCE_PATTERN.split(paragraph);
        
        StringBuilder currentChunk = new StringBuilder();
        int currentSize = 0;
        
        for (String sentence : sentences) {
            sentence = sentence.trim();
            if (sentence.isEmpty()) {
                continue;
            }
            
            int sentenceSize = sentence.length();
            
            // If sentence itself is larger than max chunk, split it (rare case)
            if (sentenceSize > MAX_CHUNK_SIZE) {
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                    currentChunk = new StringBuilder();
                    currentSize = 0;
                }
                // Split by words as last resort
                chunks.addAll(splitByWords(sentence));
                continue;
            }
            
            // Check if adding this sentence would exceed max size
            if (currentSize + sentenceSize + 1 > MAX_CHUNK_SIZE) {
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                }
                
                // Start new chunk with overlap
                String overlap = getOverlap(currentChunk.toString());
                currentChunk = new StringBuilder(overlap);
                currentSize = overlap.length();
            }
            
            // Add sentence to current chunk
            if (currentChunk.length() > 0) {
                currentChunk.append(" ");
            }
            currentChunk.append(sentence);
            currentSize = currentChunk.length();
        }
        
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }
        
        return chunks;
    }
    
    /**
     * Splits text by words as a last resort for extremely long sentences.
     */
    private List<String> splitByWords(String text) {
        List<String> chunks = new ArrayList<>();
        String[] words = text.split("\\s+");
        
        StringBuilder currentChunk = new StringBuilder();
        int currentSize = 0;
        
        for (String word : words) {
            int wordSize = word.length() + 1; // +1 for space
            
            if (currentSize + wordSize > MAX_CHUNK_SIZE) {
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                }
                currentChunk = new StringBuilder();
                currentSize = 0;
            }
            
            if (currentChunk.length() > 0) {
                currentChunk.append(" ");
            }
            currentChunk.append(word);
            currentSize = currentChunk.length();
        }
        
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }
        
        return chunks;
    }
    
    /**
     * Gets overlap text from the end of a chunk (last 150-200 tokens).
     */
    private String getOverlap(String chunk) {
        if (chunk == null || chunk.length() <= OVERLAP_SIZE) {
            return "";
        }
        
        String overlap = chunk.substring(chunk.length() - OVERLAP_SIZE);
        
        // Try to start from a sentence boundary
        int sentenceStart = overlap.indexOf('.');
        if (sentenceStart > 0 && sentenceStart < OVERLAP_SIZE / 2) {
            overlap = overlap.substring(sentenceStart + 1).trim();
        }
        
        return overlap.trim();
    }
}




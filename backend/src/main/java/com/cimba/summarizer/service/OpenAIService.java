package com.cimba.summarizer.service;

import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.service.OpenAiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeoutException;

/**
 * Service for interacting with OpenAI API for text summarization.
 * Includes retry logic for handling transient failures.
 */
@Slf4j
@Service
public class OpenAIService {
    
    private final OpenAiService openAiService;
    private final String model;
    private final int maxRetries;
    
    public OpenAIService(
            @Value("${openai.api.key}") String apiKey,
            @Value("${openai.api.model}") String model,
            @Value("${openai.api.timeout}") int timeoutSeconds,
            @Value("${openai.api.max-retries}") int maxRetries) {
        
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("${OPENAI_API_KEY}")) {
            throw new IllegalStateException("OPENAI_API_KEY environment variable is not set");
        }
        
        this.model = model;
        this.maxRetries = maxRetries;
        this.openAiService = new OpenAiService(apiKey, Duration.ofSeconds(timeoutSeconds));
    }
    
    /**
     * Summarizes a text chunk with retry logic.
     * 
     * @param chunk The text chunk to summarize
     * @param isFinalSummary Whether this is the final overall summary
     * @return The summarized text
     */
    public String summarizeChunk(String chunk, boolean isFinalSummary) {
        String prompt = isFinalSummary 
            ? buildFinalSummaryPrompt(chunk)
            : buildSectionSummaryPrompt(chunk);
        
        return executeWithRetry(prompt);
    }
    
    /**
     * Executes OpenAI API call with retry logic.
     */
    private String executeWithRetry(String prompt) {
        int attempts = 0;
        Exception lastException = null;
        
        while (attempts < maxRetries) {
            try {
                ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model(model)
                    .messages(List.of(
                        new ChatMessage(ChatMessageRole.SYSTEM.value(), 
                            "You are an expert document summarizer. Provide concise, factual summaries without hallucinations."),
                        new ChatMessage(ChatMessageRole.USER.value(), prompt)
                    ))
                    .temperature(0.3) // Lower temperature for more factual output
                    .maxTokens(500) // Limit response length for brevity
                    .build();
                
                String response = openAiService.createChatCompletion(request)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();
                
                log.debug("OpenAI API call successful on attempt {}", attempts + 1);
                return response.trim();
                
            } catch (Exception e) {
                attempts++;
                lastException = e;
                log.warn("OpenAI API call failed on attempt {}/{}: {}", attempts, maxRetries, e.getMessage());
                
                if (attempts < maxRetries) {
                    try {
                        // Exponential backoff: 1s, 2s, 4s
                        Thread.sleep(1000L * (1L << (attempts - 1)));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Interrupted during retry delay", ie);
                    }
                }
            }
        }
        
        throw new RuntimeException("Failed to get response from OpenAI API after " + maxRetries + " attempts", lastException);
    }
    
    /**
     * Builds prompt for section-wise summaries.
     */
    private String buildSectionSummaryPrompt(String chunk) {
        return String.format(
            "Summarize the following text section concisely. " +
            "Provide a bullet-point summary with key facts and main points. " +
            "Be factual and avoid adding information not present in the text. " +
            "Keep it brief (3-5 bullet points maximum).\n\n" +
            "Text section:\n%s",
            chunk
        );
    }
    
    /**
     * Builds prompt for final overall summary.
     */
    private String buildFinalSummaryPrompt(String combinedSummaries) {
        return String.format(
            "Based on the following section summaries, create a concise overall summary of the entire document. " +
            "Synthesize the key themes and main conclusions. " +
            "Provide a structured summary with:\n" +
            "- Main topic and purpose\n" +
            "- Key findings or points (3-5 bullet points)\n" +
            "- Overall conclusion or takeaway\n\n" +
            "Section summaries:\n%s",
            combinedSummaries
        );
    }
}




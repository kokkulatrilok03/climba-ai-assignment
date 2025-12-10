package com.cimba.summarizer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for document summarization results.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SummaryResponse {
    
    /**
     * List of section-wise summaries.
     */
    private List<SectionSummary> sections;
    
    /**
     * Final overall summary of the document.
     */
    private String finalSummary;
    
    /**
     * Inner class representing a single section summary.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SectionSummary {
        /**
         * Section identifier (1-based index).
         */
        private Integer id;
        
        /**
         * Summary text for this section.
         */
        private String summary;
    }
}


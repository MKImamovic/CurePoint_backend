package com.mak.CurePointBackend.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class FastAPIResponseDTO {
    private boolean success;
    private String requestId;
    private HealthResponseData data;
    private Double processingTime;
    private String error;
    private String timestamp;

    @Data
    public static class HealthResponseData {
        private String topic;
        private String explanation;
        private List<String> possibleSolutions;

        @JsonProperty("confidence_score")
        private Double confidenceScore;

        private List<String> sources;

        // Add these getters explicitly if Lombok isn't working
        public String getTopic() {
            return topic;
        }

        public String getExplanation() {
            return explanation;
        }

        public List<String> getPossibleSolutions() {
            return possibleSolutions;
        }

        public Double getConfidenceScore() {
            return confidenceScore;
        }

        public List<String> getSources() {
            return sources;
        }
    }
}
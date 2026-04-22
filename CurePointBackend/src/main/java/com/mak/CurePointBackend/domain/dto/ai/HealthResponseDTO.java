package com.mak.CurePointBackend.domain.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class HealthResponseDTO {
    private String topic;
    private String explanation;

    @JsonProperty("possibleSolutions")
    private List<String> possibleSolutions;

    @JsonProperty("recommendedFoods")
    private List<String> recommendedFoods;

    @JsonProperty("foodsToLimit")
    private List<String> foodsToLimit;

    @JsonProperty("confidenceScore")
    private Double confidenceScore;

    private List<String> sources;
}
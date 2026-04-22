package com.mak.CurePointBackend.domain.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HealthResponseDataDTO {
    private String topic;
    private String explanation;
    private List<String> possibleSolutions;

    @JsonProperty("confidence_score")
    private Double confidenceScore;

    private List<String> sources;
}

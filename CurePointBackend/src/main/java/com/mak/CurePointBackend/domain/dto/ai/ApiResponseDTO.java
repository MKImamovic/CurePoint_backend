package com.mak.CurePointBackend.domain.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ApiResponseDTO {
    private Boolean success;

    @JsonProperty("requestId")
    private String requestId;

    private HealthResponseDTO data;

    @JsonProperty("processingTime")
    private Double processingTime;

    private String error;
    private String timestamp;
}
package com.mak.CurePointBackend.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LLMResponseDTO {
    private boolean success;
    private String requestId;
    private HealthResponseDataDTO data;
    private Double processingTime;
    private String error;
    private String timestamp;
}

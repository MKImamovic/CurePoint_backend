package com.mak.CurePointBackend.domain.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class HealthQueryRequestDTO {
    @NotBlank(message = "Query cannot be empty")
    private String query;

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("sessionId")
    private String sessionId;

    @JsonProperty("requestId")
    private String requestId;
}

// ProcessQueryResponseDTO.java
package com.mak.CurePointBackend.domain.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProcessQueryResponseDTO {
    private boolean success;
    private Long responseId;
    private String responseValue;
    private String topic;
    private Double confidenceScore;
    private String requestId;
    private Double processingTime;
    private LocalDateTime responseDate;
    private String error;
}
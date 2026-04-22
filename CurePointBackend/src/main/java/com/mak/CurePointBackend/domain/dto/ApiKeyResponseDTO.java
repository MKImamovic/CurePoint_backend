package com.mak.CurePointBackend.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiKeyResponseDTO {
    private String apiKey;
    private String keyName;
    private Integer expiresInDays;
    private Long userId;
    private String generatedAt;
}

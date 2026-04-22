package com.mak.CurePointBackend.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAllergieDTO {
    private Long id;
    private Long userId;
    private Long allergyId;
    private String allergyName; // For convenience
    private LocalDateTime createdAt;
}

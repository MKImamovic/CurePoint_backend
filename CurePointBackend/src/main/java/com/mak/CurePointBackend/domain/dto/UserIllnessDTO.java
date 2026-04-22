package com.mak.CurePointBackend.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserIllnessDTO {
    private Long id;
    private Long userId;
    private String userName;     // Add this
    private String userEmail;    // Optional
    private Long illnessId;
    private String illnessName;  // Add this
    private LocalDateTime createdAt;
}
package com.mak.CurePointBackend.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserIllnessRequestDTO {
    @NotNull
    private Long userId;    // This will map to idusern

    @NotNull
    private Long illnessId; // This will map to idIllnesses
}
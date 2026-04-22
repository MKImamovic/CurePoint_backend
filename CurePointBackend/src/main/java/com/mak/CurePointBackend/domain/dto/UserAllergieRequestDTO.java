package com.mak.CurePointBackend.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserAllergieRequestDTO {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Allergy ID is required")
    private Long allergyId;
}

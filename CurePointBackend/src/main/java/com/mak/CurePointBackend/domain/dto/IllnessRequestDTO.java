package com.mak.CurePointBackend.domain.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class IllnessRequestDTO {
    @NotBlank(message = "Illness name is required")
    @Size(min = 2, max = 100, message = "Illness name must be between 2 and 100 characters")
    private String illnessName;
}

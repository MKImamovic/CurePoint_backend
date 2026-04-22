package com.mak.CurePointBackend.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApiKeyRequestDTO {
    @NotBlank(message = "Key name is required")
    private String keyName;

    @NotNull(message = "Days valid is required")
    private Integer daysValid;
}

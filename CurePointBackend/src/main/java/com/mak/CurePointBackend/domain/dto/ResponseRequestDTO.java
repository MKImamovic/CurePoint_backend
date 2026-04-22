package com.mak.CurePointBackend.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResponseRequestDTO {
    @NotBlank(message = "Response value is required")
    @Size(max = 1000, message = "Response value cannot exceed 1000 characters")
    private String responseValue;

    @NotNull(message = "User ID is required")
    private Long userId;
}

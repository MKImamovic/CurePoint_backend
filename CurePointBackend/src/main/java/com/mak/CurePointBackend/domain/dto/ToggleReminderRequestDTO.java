package com.mak.CurePointBackend.domain.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class ToggleReminderRequestDTO {

    @NotNull(message = "remindersEnabled is required")
    private Boolean remindersEnabled;
}
// CreateMedicineRequestDTO.java
package com.mak.CurePointBackend.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class CreateMedicineRequestDTO {

    @NotBlank(message = "Medicine name is required")
    private String name;

    private String dosage;

    @NotNull(message = "Per day is required")
    private Integer perDay = 1;

    private List<String> times; // ["08:00", "13:00", "20:00"]

    private Boolean remindersEnabled = true;
}
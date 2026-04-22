// MedicineResponseDTO.java
package com.mak.CurePointBackend.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicineResponseDTO {

    private Long id;
    private String name;
    private String dosage;
    private Integer perDay;
    private List<String> times;
    private Boolean remindersEnabled;
    private LocalDateTime createdAt;
    private Long userId;
}
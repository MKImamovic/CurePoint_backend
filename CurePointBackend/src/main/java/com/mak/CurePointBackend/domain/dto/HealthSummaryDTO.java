package com.mak.CurePointBackend.domain.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HealthSummaryDTO {
    private Long userId;
    private UserDTO userInfo;
    private List<IllnessDTO> illnesses;
    private List<AllergieDTO> allergies;
    private List<ResponseDTO> recentResponses;
    private int totalHealthConditions;
}

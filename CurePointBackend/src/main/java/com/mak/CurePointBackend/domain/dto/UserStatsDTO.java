package com.mak.CurePointBackend.domain.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStatsDTO {
    private Long userId;
    private String userName;
    private int totalResponses;
    private int totalIllnesses;
    private int totalAllergies;
    private int averageResponseLength;
}

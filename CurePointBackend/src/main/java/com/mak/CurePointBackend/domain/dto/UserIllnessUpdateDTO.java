package com.mak.CurePointBackend.domain.dto;


import lombok.Data;

@Data
public class UserIllnessUpdateDTO {
    private String severity;
    private String notes;
    private String diagnosisDate;
    private String treatment;
}

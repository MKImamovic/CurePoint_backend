package com.mak.CurePointBackend.domain.dto;

import lombok.Data;

@Data
public class UserAllergieUpdateDTO {
    private String severity;
    private String reactionType;
    private String notes;
    private String diagnosedDate;
}

package com.mak.CurePointBackend.domain.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDTO {
    private Long userId;
    private String name;
    private String surname;
    private String email;
    private Date birthDate;
    private Character sex;
    private Integer height;
    private Integer weight;
    private List<UserIllnessDTO> illnesses;
    private List<UserAllergieDTO> allergies;
    private List<ResponseDTO> responses;
}

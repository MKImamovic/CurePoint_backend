package com.mak.CurePointBackend.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseWithUserDTO {
    private Long responseId;
    private LocalDateTime responseDate;
    private String responseValue;
    private UserDTO user;
}

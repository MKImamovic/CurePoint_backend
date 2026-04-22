package com.mak.CurePointBackend.domain.dto;

import lombok.Data;

@Data
public class ProcessQueryRequestDTO {
    private String query;
    private Long userId;  // Your user ID from UserEntity
}
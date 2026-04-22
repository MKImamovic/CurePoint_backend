package com.mak.CurePointBackend.domain.dto;

import lombok.Data;

@Data
public class FastAPIRequestDTO {
    private String query;
    private String userId;
    private String sessionId;
    private String requestId;
}
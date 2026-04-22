package com.mak.CurePointBackend.services;

import com.mak.CurePointBackend.domain.dto.ResponseDTO;
import com.mak.CurePointBackend.domain.dto.ResponseRequestDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface ResponseService {
    ResponseDTO createResponse(ResponseRequestDTO responseRequest);
    ResponseDTO getResponseById(Long responseId);
    List<ResponseDTO> getAllResponses();
    List<ResponseDTO> getUserResponses(Long userId);
    ResponseDTO updateResponse(Long responseId, ResponseRequestDTO responseRequest);
    void deleteResponse(Long responseId);
    Long countUserResponses(Long userId);

    // Optional additional methods:
    List<ResponseDTO> getRecentResponses(Long userId, int limit);
    List<ResponseDTO> searchResponses(String keyword);
    List<ResponseDTO> getResponsesByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    ResponseDTO getLatestUserResponse(Long userId);


}

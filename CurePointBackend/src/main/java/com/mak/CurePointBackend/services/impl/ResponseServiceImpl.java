package com.mak.CurePointBackend.services.impl;

import com.mak.CurePointBackend.domain.entities.ResponseEntity;
import com.mak.CurePointBackend.domain.entities.UserEntity;
import com.mak.CurePointBackend.domain.dto.ResponseDTO;
import com.mak.CurePointBackend.domain.dto.ResponseRequestDTO;
import com.mak.CurePointBackend.repositories.ResponseRepository;
import com.mak.CurePointBackend.repositories.UserRepository;
import com.mak.CurePointBackend.services.ResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class ResponseServiceImpl implements ResponseService {

    private final ResponseRepository responseRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ResponseDTO createResponse(ResponseRequestDTO responseRequest) {
        UserEntity user = userRepository.findById(responseRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        ResponseEntity response = ResponseEntity.builder()
                .responseValue(responseRequest.getResponseValue())
                .responseDate(LocalDateTime.now())
                .user(user)
                .build();

        ResponseEntity savedResponse = responseRepository.save(response);
        return convertToDTO(savedResponse);
    }

    @Override
    public ResponseDTO getResponseById(Long responseId) {
        ResponseEntity response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found"));
        return convertToDTO(response);
    }

    @Override
    public List<ResponseDTO> getAllResponses() {
        return responseRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResponseDTO> getUserResponses(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return responseRepository.findByUser(user).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ResponseDTO updateResponse(Long responseId, ResponseRequestDTO responseRequest) {
        ResponseEntity response = responseRepository.findById(responseId)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        response.setResponseValue(responseRequest.getResponseValue());
        // Optionally update responseDate: response.setResponseDate(LocalDateTime.now());

        ResponseEntity updatedResponse = responseRepository.save(response);
        return convertToDTO(updatedResponse);
    }

    @Override
    @Transactional
    public void deleteResponse(Long responseId) {
        if (!responseRepository.existsById(responseId)) {
            throw new RuntimeException("Response not found");
        }
        responseRepository.deleteById(responseId);
    }

    @Override
    public Long countUserResponses(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return (long) responseRepository.findByUser(user).size();
        // Or add this method to repository: long countByUser(UserEntity user);
    }

    // Optional: Add these methods to ResponseRepository for better performance
    // @Query("SELECT COUNT(r) FROM ResponseEntity r WHERE r.user.userId = :userId")
    // Long countByUserId(@Param("userId") Long userId);

    private ResponseDTO convertToDTO(ResponseEntity response) {
        return ResponseDTO.builder()
                .responseId(response.getResponseId())
                .responseDate(response.getResponseDate())
                .responseValue(response.getResponseValue())
                .userId(response.getUser().getUserId())
                .userName(response.getUser().getName() + " " + response.getUser().getSurname())
                .build();
    }

    // Optional helper method for UserServiceImpl
    public ResponseDTO convertToResponseDTO(ResponseEntity response) {
        return convertToDTO(response);
    }
    @Override
    public List<ResponseDTO> getRecentResponses(Long userId, int limit) {
        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, limit);

        List<ResponseEntity> responses = responseRepository.findRecentByUser(userId, pageable);
        return responses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResponseDTO> searchResponses(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllResponses(); // Return all if no keyword
        }
        List<ResponseEntity> responses = responseRepository.searchByContent(keyword);
        return responses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResponseDTO> getResponsesByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        List<ResponseEntity> responses = responseRepository.findByUserAndDateRange(userId, startDate, endDate);
        return responses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ResponseDTO getLatestUserResponse(Long userId) {
        List<ResponseDTO> recent = getRecentResponses(userId, 1);
        return recent.isEmpty() ? null : recent.get(0);
    }


}

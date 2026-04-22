package com.mak.CurePointBackend.services.impl;

import com.mak.CurePointBackend.domain.dto.*;
import com.mak.CurePointBackend.domain.entities.ResponseEntity;
import com.mak.CurePointBackend.domain.entities.UserEntity;
import com.mak.CurePointBackend.repositories.ResponseRepository;
import com.mak.CurePointBackend.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class LLMIntegrationService {

    @Value("${fastapi.url:http://localhost:8000}")
    private String fastApiUrl;

    private final RestTemplate restTemplate;
    private final ResponseRepository responseRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public LLMIntegrationService(
            RestTemplate restTemplate,
            ResponseRepository responseRepository,
            UserRepository userRepository,
            ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.responseRepository = responseRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ProcessQueryResponseDTO processHealthQuery(ProcessQueryRequestDTO request) {
        ProcessQueryResponseDTO responseDTO = new ProcessQueryResponseDTO();

        try {
            // 1. Find user
            Optional<UserEntity> userOptional = userRepository.findById(request.getUserId());
            if (userOptional.isEmpty()) {
                responseDTO.setSuccess(false);
                responseDTO.setError("User not found");
                return responseDTO;
            }
            UserEntity user = userOptional.get();

            // 2. Prepare request for FastAPI
            String requestId = generateRequestId();
            FastAPIRequestDTO fastApiRequest = new FastAPIRequestDTO();
            fastApiRequest.setQuery(request.getQuery());

            // Use getUserId() since field is named userId
            fastApiRequest.setUserId(String.valueOf(user.getUserId()));
            fastApiRequest.setRequestId(requestId);

            // 3. Call FastAPI
            FastAPIResponseDTO fastApiResponse = callFastAPI(fastApiRequest);

            // 4. Process FastAPI response
            if (!fastApiResponse.isSuccess()) {
                responseDTO.setSuccess(false);
                responseDTO.setError("FastAPI error: " + fastApiResponse.getError());
                return responseDTO;
            }

            // 5. Format response for storage
            String formattedResponse = formatResponseForStorage(fastApiResponse);

            // 6. Save to database
            ResponseEntity responseEntity = ResponseEntity.builder()
                    .responseDate(LocalDateTime.now())
                    .responseValue(formattedResponse)
                    .originalQuery(request.getQuery())
                    .requestId(requestId)
                    .processingTime(fastApiResponse.getProcessingTime())
                    .confidenceScore(fastApiResponse.getData() != null ?
                            fastApiResponse.getData().getConfidenceScore() : null)
                    .user(user)
                    .build();

            ResponseEntity savedEntity = responseRepository.save(responseEntity);

            // 7. Prepare response DTO
            responseDTO.setSuccess(true);
            responseDTO.setResponseId(savedEntity.getResponseId());
            responseDTO.setResponseValue(savedEntity.getResponseValue());
            responseDTO.setTopic(fastApiResponse.getData() != null ?
                    fastApiResponse.getData().getTopic() : "Health Response");
            responseDTO.setConfidenceScore(savedEntity.getConfidenceScore());
            responseDTO.setRequestId(savedEntity.getRequestId());
            responseDTO.setProcessingTime(savedEntity.getProcessingTime());
            responseDTO.setResponseDate(savedEntity.getResponseDate());

        } catch (Exception e) {
            responseDTO.setSuccess(false);
            responseDTO.setError("Processing failed: " + e.getMessage());
        }

        return responseDTO;
    }

    private FastAPIResponseDTO callFastAPI(FastAPIRequestDTO request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<FastAPIRequestDTO> entity = new HttpEntity<>(request, headers);

            // Use fully qualified name to avoid conflict
            org.springframework.http.ResponseEntity<FastAPIResponseDTO> response =
                    restTemplate.exchange(
                            fastApiUrl + "/api/process",
                            HttpMethod.POST,
                            entity,
                            FastAPIResponseDTO.class
                    );

            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                FastAPIResponseDTO errorResponse = new FastAPIResponseDTO();
                errorResponse.setSuccess(false);
                errorResponse.setError("HTTP Status: " + response.getStatusCode());
                return errorResponse;
            }

        } catch (Exception e) {
            FastAPIResponseDTO errorResponse = new FastAPIResponseDTO();
            errorResponse.setSuccess(false);
            errorResponse.setError("Connection failed: " + e.getMessage());
            return errorResponse;
        }
    }

    private String formatResponseForStorage(FastAPIResponseDTO response) {
        try {
            if (response.getData() == null) {
                return "No response data available";
            }

            FastAPIResponseDTO.HealthResponseData data = response.getData(); // FIXED: HealthResponseData not HealthResponseDate
            StringBuilder sb = new StringBuilder();

            sb.append("Topic: ").append(data.getTopic()).append("\n\n");
            sb.append("Explanation: ").append(data.getExplanation()).append("\n\n");
            sb.append("Possible Solutions:\n");

            if (data.getPossibleSolutions() != null) {
                for (String solution : data.getPossibleSolutions()) {
                    sb.append("• ").append(solution).append("\n");
                }
            }

            if (data.getSources() != null && !data.getSources().isEmpty()) {
                sb.append("\nSources: ");
                sb.append(String.join(", ", data.getSources()));
            }

            return sb.toString();

        } catch (Exception e) {
            return "Error formatting response: " + e.getMessage();
        }
    }

    private String generateRequestId() {
        return "req_" + UUID.randomUUID().toString().substring(0, 8);
    }

    public String testFastAPIConnection() {
        try {
            String url = fastApiUrl + "/health";
            String response = restTemplate.getForObject(url, String.class);
            return "FastAPI Connection: SUCCESS\n" + response;
        } catch (Exception e) {
            return "FastAPI Connection: FAILED\n" + e.getMessage();
        }
    }
}
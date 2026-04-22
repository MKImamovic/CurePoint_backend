package com.mak.CurePointBackend.services.impl;

import com.mak.CurePointBackend.domain.dto.ai.HealthQueryRequestDTO;
import com.mak.CurePointBackend.domain.dto.LLMResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.UUID;

@Service
public class LLMService {

    @Value("${fastapi.url:http://localhost:8000}")
    private String fastApiUrl;

    private final RestTemplate restTemplate;

    public LLMService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public LLMResponseDTO sendToFastAPI(String query, String userId) {
        return sendToFastAPI(query, userId, null, null);
    }

    public LLMResponseDTO sendToFastAPI(String query, String userId, String sessionId, String requestId) {
        // Prepare the request
        HealthQueryRequestDTO request = new HealthQueryRequestDTO();
        request.setQuery(query);
        request.setUserId(userId);
        request.setSessionId(sessionId);
        request.setRequestId(requestId != null ? requestId : generateRequestId());

        // Set headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("User-Agent", "SpringBoot-HealthApp/1.0");

        HttpEntity<HealthQueryRequestDTO> entity = new HttpEntity<>(request, headers);

        try {
            // Send POST request to FastAPI
            String url = fastApiUrl + "/api/process";
            ResponseEntity<LLMResponseDTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    LLMResponseDTO.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                return createErrorResponse("FastAPI returned status: " + response.getStatusCode());
            }

        } catch (HttpClientErrorException e) {
            return createErrorResponse("HTTP Client Error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return createErrorResponse("Connection failed. Is FastAPI running? " + e.getMessage());
        } catch (Exception e) {
            return createErrorResponse("Unexpected error: " + e.getMessage());
        }
    }

    private String generateRequestId() {
        return "req_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private LLMResponseDTO createErrorResponse(String error) {
        LLMResponseDTO response = new LLMResponseDTO();
        response.setSuccess(false);
        response.setError(error);
        return response;
    }

    public String testConnection() {
        try {
            String url = fastApiUrl + "/health";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return "Connected to FastAPI: " + response.getBody();
        } catch (Exception e) {
            return "Failed to connect to FastAPI: " + e.getMessage();
        }
    }
}

package com.mak.CurePointBackend.services.impl;

import com.mak.CurePointBackend.domain.dto.ai.ApiResponseDTO;  // Your DTO
import com.mak.CurePointBackend.domain.dto.ai.HealthQueryRequestDTO;
import com.mak.CurePointBackend.domain.dto.ai.HealthResponseDTO;
// Remove: import io.swagger.v3.oas.annotations.responses.ApiResponse;  // WRONG ONE!
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class AiHealthService {
    @Value("${ai.service.url:http://localhost:8000}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate;
    private final WebClient webClient;

    @Autowired
    public AiHealthService(RestTemplate restTemplate, WebClient webClient) {
        this.restTemplate = restTemplate;
        this.webClient = webClient;
    }

    // Method 1: Using RestTemplate (synchronous)
    public ApiResponseDTO queryHealthAssistantSync(HealthQueryRequestDTO request) {  // Changed return type
        try {
            // Generate request ID if not provided
            if (request.getRequestId() == null) {
                request.setRequestId(UUID.randomUUID().toString());
            }

            String url = aiServiceUrl + "/api/process";

            log.info("Calling AI service: {}", url);
            log.info("Query: {}", request.getQuery());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<HealthQueryRequestDTO> entity = new HttpEntity<>(request, headers);

            ResponseEntity<ApiResponseDTO> response = restTemplate.exchange(  // Changed to ApiResponseDTO
                    url,
                    HttpMethod.POST,
                    entity,
                    ApiResponseDTO.class  // Changed to ApiResponseDTO
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                log.info("AI service responded successfully");
                return response.getBody();
            } else {
                throw new RuntimeException("AI service returned: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("Error calling AI service: {}", e.getMessage(), e);
            return createErrorResponse(request.getRequestId(), e.getMessage());
        }
    }

    // Method 2: Using WebClient (asynchronous - recommended)
    public Mono<ApiResponseDTO> queryHealthAssistantAsync(HealthQueryRequestDTO request) {  // Changed return type
        // Generate request ID if not provided
        if (request.getRequestId() == null) {
            request.setRequestId(UUID.randomUUID().toString());
        }

        log.info("Calling AI service asynchronously for request: {}", request.getRequestId());

        return webClient.post()
                .uri("/api/process")
                .bodyValue(request)
                .retrieve()
                .onStatus(
                        status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> {
                                    log.error("AI service error: {}", errorBody);
                                    return Mono.error(new RuntimeException("AI service error: " + errorBody));
                                })
                )
                .bodyToMono(ApiResponseDTO.class)  // Changed to ApiResponseDTO
                .doOnSuccess(response -> log.info("AI service responded successfully"))
                .doOnError(error -> log.error("Error calling AI service: {}", error.getMessage()))
                .onErrorResume(error -> Mono.just(createErrorResponse(request.getRequestId(), error.getMessage())));
    }

    // Method 3: Direct test endpoint
    public Mono<ApiResponseDTO> testAgentDirectly(String query) {  // Changed return type
        HealthQueryRequestDTO request = new HealthQueryRequestDTO();
        request.setQuery(query);
        request.setRequestId(UUID.randomUUID().toString());

        log.info("Testing AI agent directly with query: {}", query);

        return webClient.post()
                .uri("/api/agent-test")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ApiResponseDTO.class);  // Changed to ApiResponseDTO
    }

    // Method 4: Health check
    public Mono<String> checkAiServiceHealth() {
        return webClient.get()
                .uri("/health")
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(error -> Mono.just("{\"status\":\"DOWN\",\"error\":\"" + error.getMessage() + "\"}"));
    }

    private ApiResponseDTO createErrorResponse(String requestId, String error) {  // Changed return type
        ApiResponseDTO response = new ApiResponseDTO();  // Your DTO class
        response.setSuccess(false);
        response.setRequestId(requestId);
        response.setError(error);
        response.setTimestamp(java.time.LocalDateTime.now().toString());
        return response;
    }

    // Method 5: Simple response builder for fallback
    public HealthResponseDTO createFallbackResponse(String query) {
        HealthResponseDTO response = new HealthResponseDTO();
        response.setTopic("General Health Advice");
        response.setExplanation("Unable to reach AI assistant. Please try again later.");
        response.setPossibleSolutions(List.of(
                "Consult with a healthcare professional",
                "Eat a balanced diet",
                "Stay hydrated",
                "Get regular exercise"
        ));
        response.setConfidenceScore(0.5);
        response.setSources(List.of("Spring Boot Fallback"));
        return response;
    }
    public ApiResponseDTO testAgentDirectlySync(String query) {
        try {
            HealthQueryRequestDTO request = new HealthQueryRequestDTO();
            request.setQuery(query);
            request.setRequestId(UUID.randomUUID().toString());

            String url = aiServiceUrl + "/api/agent-test";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<HealthQueryRequestDTO> entity = new HttpEntity<>(request, headers);

            ResponseEntity<ApiResponseDTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    ApiResponseDTO.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            } else {
                return createErrorResponse(request.getRequestId(),
                        "Test failed with status: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("Error testing agent: {}", e.getMessage(), e);
            return createErrorResponse(UUID.randomUUID().toString(), e.getMessage());
        }
    }

    public String checkAiServiceHealthSync() {
        try {
            String url = aiServiceUrl + "/health";

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                return "{\"status\":\"DOWN\",\"error\":\"Service returned: " +
                        response.getStatusCode() + "\"}";
            }

        } catch (Exception e) {
            return "{\"status\":\"DOWN\",\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
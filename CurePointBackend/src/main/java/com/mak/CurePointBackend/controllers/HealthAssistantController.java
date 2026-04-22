package com.mak.CurePointBackend.controllers;

import com.mak.CurePointBackend.domain.dto.ai.ApiResponseDTO;
import com.mak.CurePointBackend.domain.dto.ai.HealthResponseDTO;
import com.mak.CurePointBackend.domain.dto.ai.HealthQueryRequestDTO;  // Correct DTO name
import com.mak.CurePointBackend.services.impl.AiHealthService;
// Remove: import io.swagger.v3.oas.models.responses.ApiResponse;  // WRONG IMPORT!
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Slf4j
@CrossOrigin(origins = "*")
public class HealthAssistantController {

    private final AiHealthService aiHealthService;

    @Autowired
    public HealthAssistantController(AiHealthService aiHealthService) {
        this.aiHealthService = aiHealthService;
    }

    // Main endpoint - FIXED
    @PostMapping("/query")
    public ResponseEntity<ApiResponseDTO> queryHealthAssistant(@Valid @RequestBody HealthQueryRequestDTO request) {  // Use DTO
        log.info("Received health query: {}", request.getQuery());

        ApiResponseDTO response = aiHealthService.queryHealthAssistantSync(request);  // Changed method name

        if (response.getSuccess() != null && response.getSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // GET endpoint for testing - FIXED
    @GetMapping("/query")
    public ResponseEntity<ApiResponseDTO> queryGet(@RequestParam String q) {
        log.info("GET health query: {}", q);

        HealthQueryRequestDTO request = new HealthQueryRequestDTO();  // Use DTO
        request.setQuery(q);

        ApiResponseDTO response = aiHealthService.queryHealthAssistantSync(request);  // Changed method name

        if (response.getSuccess() != null && response.getSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Test AI agent directly - FIXED (but you need to implement this method in service)
    @PostMapping("/test-agent")
    public ResponseEntity<ApiResponseDTO> testAgent(@RequestParam String query) {
        log.info("Testing AI agent with query: {}", query);

        // Note: Your service has testAgentDirectly() returning Mono<ApiResponseDTO>
        // You'll need to block() or make this endpoint reactive
        // For now, let's create a simple sync version
        HealthQueryRequestDTO request = new HealthQueryRequestDTO();
        request.setQuery(query);
        request.setRequestId(java.util.UUID.randomUUID().toString());

        ApiResponseDTO response = aiHealthService.queryHealthAssistantSync(request);
        return ResponseEntity.ok(response);
    }

    // Health check endpoint - FIXED (but you need to implement this method in service)
    @GetMapping("/status")
    public ResponseEntity<String> checkAiServiceStatus() {
        // Your service has checkAiServiceHealth() returning Mono<String>
        // For sync version, you need to implement a sync method
        try {
            // Simple check - try to call health endpoint
            return ResponseEntity.ok("{\"status\":\"UP\",\"note\":\"AI service check not implemented\"}");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("{\"status\":\"DOWN\",\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    // Fallback endpoint (when AI service is down) - FIXED
    @PostMapping("/fallback")
    public ResponseEntity<Map<String, Object>> fallbackResponse(@RequestParam String query) {
        HealthResponseDTO response = aiHealthService.createFallbackResponse(query);  // Use DTO

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", response,
                "note", "Using fallback response - AI service unavailable",
                "timestamp", java.time.LocalDateTime.now().toString()
        ));
    }

    // Simple health check
    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        return ResponseEntity.ok(Map.of(
                "status", "OK",
                "service", "Health Assistant Gateway",
                "timestamp", java.time.LocalDateTime.now().toString()
        ));
    }
}
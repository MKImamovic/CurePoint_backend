package com.mak.CurePointBackend.controllers;

import com.mak.CurePointBackend.domain.dto.LLMResponseDTO;
import com.mak.CurePointBackend.services.impl.LLMService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@CrossOrigin(origins = "*")
public class HealthController {

    @Autowired
    private com.mak.CurePointBackend.services.impl.LLMService llmService;

    @PostMapping("/query")
    public ResponseEntity<Map<String, Object>> processHealthQuery(
            @RequestParam String query,
            @RequestParam(required = false) String userId) {

        LLMResponseDTO response = llmService.sendToFastAPI(query, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("success", response.isSuccess());
        result.put("fastapi_response", response);
        result.put("processed_at", java.time.LocalDateTime.now().toString());

        if (response.isSuccess()) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(500).body(result);
        }
    }

    @PostMapping("/query-json")
    public ResponseEntity<?> processHealthQueryJson(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        String userId = request.get("userId");
        String sessionId = request.get("sessionId");
        String requestId = request.get("requestId");

        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Query is required");
        }

        LLMResponseDTO response = llmService.sendToFastAPI(query, userId, sessionId, requestId);

        Map<String, Object> result = new HashMap<>();
        result.put("success", response.isSuccess());
        result.put("fastapi_response", response);
        result.put("springboot_processed_at", java.time.LocalDateTime.now().toString());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/test-connection")
    public ResponseEntity<String> testConnection() {
        String result = llmService.testConnection();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> getStatus() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "Spring Boot Health Service");
        status.put("fastapi_url", "http://localhost:8000");
        return ResponseEntity.ok(status);
    }
}

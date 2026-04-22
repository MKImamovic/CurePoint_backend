package com.mak.CurePointBackend.controllers;

import com.mak.CurePointBackend.domain.dto.ApiKeyRequestDTO;
import com.mak.CurePointBackend.domain.dto.ApiKeyResponseDTO;
import com.mak.CurePointBackend.services.auth.ApiKeyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping("/generate")
    public ResponseEntity<ApiKeyResponseDTO> generateApiKey(
            @Valid @RequestBody ApiKeyRequestDTO request) {

        try {
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            String userId;
            if (authentication.getPrincipal() instanceof UserDetails userDetails) {
                // Extract user ID from UserDetails
                userId = userDetails.getUsername(); // Assuming username is user ID
            } else {
                userId = authentication.getName();
            }

            log.info("Generating API key for user: {}, key name: {}, valid for {} days",
                    userId, request.getKeyName(), request.getDaysValid());

            // Generate API key
            String apiKey = apiKeyService.generateApiKey(
                    userId,
                    request.getKeyName(),
                    request.getDaysValid()
            );

            // Create response DTO
            ApiKeyResponseDTO response = ApiKeyResponseDTO.builder()
                    .apiKey(apiKey) // Note: This should only be shown ONCE
                    .keyName(request.getKeyName())
                    .expiresInDays(request.getDaysValid())
                    .userId(Long.parseLong(userId)) // Assuming user ID is Long
                    .generatedAt(DateTimeFormatter.ISO_INSTANT.format(Instant.now()))
                    .build();

            log.warn("API Key generated for user {}: {}", userId, apiKey);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to generate API key", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/list")
    public ResponseEntity<Map<String, ApiKeyService.ApiKeyDetails>> listApiKeys() {
        try {
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            String userId = authentication.getName();
            log.debug("Listing API keys for user: {}", userId);

            // Get user's API keys
            Map<String, ApiKeyService.ApiKeyDetails> apiKeys =
                    apiKeyService.getUserApiKeys(userId);

            return ResponseEntity.ok(apiKeys);

        } catch (Exception e) {
            log.error("Failed to list API keys", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/revoke/{apiKey}")
    public ResponseEntity<Void> revokeApiKey(@PathVariable String apiKey) {
        try {
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            String userId = authentication.getName();

            // Verify the API key belongs to this user
            String keyUserId = apiKeyService.getUserIdFromApiKey(apiKey);
            if (keyUserId == null || !keyUserId.equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            log.info("Revoking API key: {}... for user: {}",
                    apiKey.substring(0, Math.min(apiKey.length(), 10)), userId);

            apiKeyService.revokeApiKey(apiKey);

            return ResponseEntity.ok().build();

        } catch (Exception e) {
            log.error("Failed to revoke API key", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/validate/{apiKey}")
    public ResponseEntity<Boolean> validateApiKey(@PathVariable String apiKey) {
        try {
            boolean isValid = apiKeyService.validateApiKey(apiKey);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            log.error("Failed to validate API key", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
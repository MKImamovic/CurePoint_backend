package com.mak.CurePointBackend.services.auth;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class ApiKeyService {

    @Value("${api.key.header:X-API-Key}")
    private String apiKeyHeader;

    @Value("${api.key.prefix:cpk_}")
    private String apiKeyPrefix;

    // CONSTANT API KEY - Always available
    private static final String CONSTANT_API_KEY = "cpk_be0794eabafe4bc4b5268891fe7403e6";

    // In production, store in database
    private final Map<String, ApiKeyDetails> apiKeys = new HashMap<>();

    @Data
    public static class ApiKeyDetails {
        private String key;
        private String name;
        private String userId;
        private Date expiresAt;
        private boolean active = true;

        // Constructors
        public ApiKeyDetails() {}

        public ApiKeyDetails(String key, String name, String userId, Date expiresAt, boolean active) {
            this.key = key;
            this.name = name;
            this.userId = userId;
            this.expiresAt = expiresAt;
            this.active = active;
        }
    }

    public String generateApiKey(String userId, String name, int daysValid) {
        log.debug("Generating API key for user: {}, name: {}, valid for {} days", userId, name, daysValid);

        String prefix = getApiKeyPrefix();
        String apiKey = prefix + UUID.randomUUID().toString().replace("-", "");

        ApiKeyDetails details = new ApiKeyDetails();
        details.setKey(apiKey);
        details.setName(name);
        details.setUserId(userId);
        details.setExpiresAt(Date.from(Instant.now().plus(daysValid, ChronoUnit.DAYS)));
        details.setActive(true);

        apiKeys.put(apiKey, details);
        log.info("Generated API key: {}... for user: {}", apiKey.substring(0, Math.min(apiKey.length(), 10)), userId);
        return apiKey;
    }

    public boolean validateApiKey(String apiKey) {
        if (apiKey == null) {
            log.debug("API key validation failed: null API key");
            return false;
        }

        String prefix = getApiKeyPrefix();
        if (!apiKey.startsWith(prefix)) {
            log.debug("API key validation failed: invalid prefix. Expected: {}, Got: {}", prefix,
                    apiKey.substring(0, Math.min(apiKey.length(), prefix.length())));
            return false;
        }

        ApiKeyDetails details = apiKeys.get(apiKey);
        if (details == null) {
            log.debug("API key validation failed: key not found");
            return false;
        }

        if (!details.isActive()) {
            log.debug("API key validation failed: key inactive");
            return false;
        }

        if (details.getExpiresAt() != null && details.getExpiresAt().before(new Date())) {
            log.debug("API key validation failed: key expired");
            return false;
        }

        log.debug("API key validation successful for user: {}", details.getUserId());
        return true;
    }

    public String getUserIdFromApiKey(String apiKey) {
        if (apiKey == null) {
            return null;
        }

        ApiKeyDetails details = apiKeys.get(apiKey);
        if (details == null) {
            log.warn("No API key details found for key: {}...",
                    apiKey.substring(0, Math.min(apiKey.length(), 10)));
            return null;
        }
        return details.getUserId();
    }

    public void revokeApiKey(String apiKey) {
        if (apiKey == null) {
            return;
        }

        // Don't allow revoking the constant key
        if (CONSTANT_API_KEY.equals(apiKey)) {
            log.warn("Cannot revoke constant API key: {}", apiKey);
            return;
        }

        ApiKeyDetails details = apiKeys.get(apiKey);
        if (details != null) {
            details.setActive(false);
            log.info("Revoked API key: {}...", apiKey.substring(0, Math.min(apiKey.length(), 10)));
        } else {
            log.warn("Attempted to revoke non-existent API key: {}...",
                    apiKey.substring(0, Math.min(apiKey.length(), 10)));
        }
    }

    public String getApiKeyHeader() {
        String header = apiKeyHeader;
        if (header == null || header.trim().isEmpty()) {
            header = "X-API-Key";
            log.warn("API key header not configured, using default: {}", header);
        }
        log.debug("API Key Header: {}", header);
        return header;
    }

    public String getApiKeyPrefix() {
        String prefix = apiKeyPrefix;
        if (prefix == null || prefix.trim().isEmpty()) {
            prefix = "cpk_";
            log.warn("API key prefix not configured, using default: {}", prefix);
        }
        return prefix;
    }

    // Get the constant API key
    public String getConstantApiKey() {
        return CONSTANT_API_KEY;
    }

    // Additional helper methods
    public Map<String, ApiKeyDetails> getUserApiKeys(String userId) {
        Map<String, ApiKeyDetails> userKeys = new HashMap<>();
        for (Map.Entry<String, ApiKeyDetails> entry : apiKeys.entrySet()) {
            if (entry.getValue().getUserId() != null &&
                    entry.getValue().getUserId().equals(userId) &&
                    entry.getValue().isActive()) {
                userKeys.put(entry.getKey(), entry.getValue());
            }
        }
        return userKeys;
    }

    public boolean isApiKeyActive(String apiKey) {
        if (apiKey == null) {
            return false;
        }

        ApiKeyDetails details = apiKeys.get(apiKey);
        return details != null && details.isActive();
    }

    public Date getApiKeyExpiration(String apiKey) {
        if (apiKey == null) {
            return null;
        }

        ApiKeyDetails details = apiKeys.get(apiKey);
        return details != null ? details.getExpiresAt() : null;
    }

    // Initialize with default values if properties are not set
    @jakarta.annotation.PostConstruct
    public void init() {
        log.info("ApiKeyService initialized");
        log.info("API Key Header configured as: {}", getApiKeyHeader());
        log.info("API Key Prefix configured as: {}", getApiKeyPrefix());

        // ALWAYS create the constant API key on startup
        String constantKey = CONSTANT_API_KEY;

        // Check if constant key already exists
        if (!apiKeys.containsKey(constantKey)) {
            ApiKeyDetails constantKeyDetails = new ApiKeyDetails();
            constantKeyDetails.setKey(constantKey);
            constantKeyDetails.setName("Constant Postman Key");
            constantKeyDetails.setUserId("1"); // Default user ID
            constantKeyDetails.setExpiresAt(Date.from(Instant.now().plus(3650, ChronoUnit.DAYS))); // 10 years
            constantKeyDetails.setActive(true);

            apiKeys.put(constantKey, constantKeyDetails);

            log.info("========================================================");
            log.info("CONSTANT API KEY CREATED/RESTORED:");
            log.info("Key: {}", constantKey);
            log.info("Name: Constant Postman Key");
            log.info("User ID: 1");
            log.info("Expires: {}", constantKeyDetails.getExpiresAt());
            log.info("========================================================");
        } else {
            log.info("Constant API key already exists in memory");
        }

        // Also create a test key for user 1 if it doesn't exist
        String testKey = generateApiKey("1", "Test Key", 30);
        log.info("Generated test key for user 1: {}...", testKey.substring(0, Math.min(testKey.length(), 10)));

        // Test validation
        log.info("Testing constant key validation: {}", validateApiKey(constantKey));
        log.info("Constant key user ID: {}", getUserIdFromApiKey(constantKey));

        // Log all available keys
        log.info("Total API keys in memory: {}", apiKeys.size());
        for (String key : apiKeys.keySet()) {
            log.info("Available key: {}...", key.substring(0, Math.min(key.length(), 10)));
        }
    }
}
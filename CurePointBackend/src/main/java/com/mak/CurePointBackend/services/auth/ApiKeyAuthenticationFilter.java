package com.mak.CurePointBackend.services.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyService apiKeyService;
    private final CustomUserDetailsService userDetailsService;

    private static final String DEFAULT_API_KEY_HEADER = "X-API-Key";

    // List of endpoints that should NEVER be processed by this filter
    private static final List<String> SKIP_ENDPOINTS = Arrays.asList(
            "/api/auth/",
            "/swagger-ui/",
            "/v3/api-docs/",
            "/error",
            "/h2-console/",
            "/health",
            "/actuator/health"
    );

    // List of endpoints that are public but we still want to validate API keys if provided
    private static final List<String> PUBLIC_ENDPOINTS_WITH_OPTIONAL_AUTH = Arrays.asList(
            "/api/illnesses/"
    );

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        String path = request.getServletPath();
        log.debug("Checking if should filter path: {}", path);

        // Skip API key check for SKIP_ENDPOINTS (these go straight through)
        return SKIP_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getServletPath();
        log.debug("Processing request for path: {}", path);

        // Check endpoint type
        boolean isPublicWithOptionalAuth = PUBLIC_ENDPOINTS_WITH_OPTIONAL_AUTH.stream().anyMatch(path::startsWith);
        boolean isLlmEndpoint = path.startsWith("/api/llm/");
        boolean isProtectedEndpoint = !isPublicWithOptionalAuth && !isLlmEndpoint &&
                !SKIP_ENDPOINTS.stream().anyMatch(path::startsWith);

        // Get API key
        String apiKeyHeaderName = getApiKeyHeaderName();
        String apiKey = request.getHeader(apiKeyHeaderName);

        log.debug("API key from header: {}", apiKey != null ? "***" + (apiKey.length() > 4 ? apiKey.substring(apiKey.length() - 4) : apiKey) : "null");

        // ========== NO API KEY PROVIDED ==========
        if (apiKey == null || apiKey.isEmpty()) {
            if (isLlmEndpoint) {
                // LLM endpoints REQUIRE API key
                log.warn("No API key provided for LLM endpoint: {}", path);
                sendUnauthorizedError(response, "API key required for LLM endpoints");
                return;
            } else if (isPublicWithOptionalAuth) {
                // Public endpoints with optional auth - allow without API key
                log.debug("Public endpoint without API key - allowing access: {}", path);
                filterChain.doFilter(request, response);
                return;
            } else if (isProtectedEndpoint) {
                // Protected endpoints without API key - let JWT filter handle it
                log.debug("Protected endpoint without API key - delegating to JWT filter: {}", path);
                filterChain.doFilter(request, response);
                return;
            } else {
                // Should not happen, but just continue
                filterChain.doFilter(request, response);
                return;
            }
        }

        // ========== API KEY PROVIDED ==========
        try {
            log.debug("Validating API key for path: {}", path);

            if (!apiKeyService.validateApiKey(apiKey)) {
                log.warn("Invalid API key provided for endpoint: {}", path);
                sendUnauthorizedError(response, "Invalid API Key");
                return;
            }

            // API key is valid - set up authentication
            String userId = apiKeyService.getUserIdFromApiKey(apiKey);
            log.debug("API key valid for user ID: {}", userId);

            if (userId != null) {
                UserDetails userDetails = userDetailsService.loadUserById(Long.parseLong(userId));
                log.debug("User details loaded: {}", userDetails.getUsername());

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.debug("Authentication set for user: {}", userDetails.getUsername());
            } else {
                // If no user ID associated, create a generic API client authentication
                log.debug("Creating generic API client authentication");
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        "api-client",
                        null,
                        null
                );
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

        } catch (NumberFormatException e) {
            log.error("Invalid user ID format from API key", e);
            sendUnauthorizedError(response, "Invalid user configuration");
            return;
        } catch (Exception e) {
            log.error("Authentication error for API key", e);
            sendUnauthorizedError(response, "Authentication error: " + e.getMessage());
            return;
        }

        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }

    private String getApiKeyHeaderName() {
        try {
            String header = apiKeyService.getApiKeyHeader();
            return (header != null && !header.isEmpty()) ? header : DEFAULT_API_KEY_HEADER;
        } catch (Exception e) {
            log.warn("Failed to get API key header from service, using default", e);
            return DEFAULT_API_KEY_HEADER;
        }
    }

    private void sendUnauthorizedError(HttpServletResponse response, String errorMessage) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"" + errorMessage + "\"}");
    }
}
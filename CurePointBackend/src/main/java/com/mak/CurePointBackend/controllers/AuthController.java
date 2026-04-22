package com.mak.CurePointBackend.controllers;

import com.mak.CurePointBackend.domain.dto.*;
import com.mak.CurePointBackend.services.auth.ApiKeyService;
import com.mak.CurePointBackend.services.auth.JwtService;
import com.mak.CurePointBackend.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final ApiKeyService apiKeyService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO<AuthResponseDTO>> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {
            log.info("Login attempt for email: {}", loginDTO.getEmail());

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDTO.getEmail(),
                            loginDTO.getPassword()
                    )
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String jwtToken = jwtService.generateToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails.getUsername());

            // Get user info
            UserDTO userDTO = userService.loginUser(loginDTO);

            AuthResponseDTO response = AuthResponseDTO.builder()
                    .token(jwtToken)
                    .refreshToken(refreshToken)
                    .user(userDTO)
                    .build();

            log.info("Login successful for user: {}", userDTO.getEmail());
            return ResponseEntity.ok(ApiResponseDTO.success("Login successful", response));

        } catch (Exception e) {
            log.error("Login failed for email: {}", loginDTO.getEmail(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponseDTO.error("Invalid credentials"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<UserDTO>> register(@Valid @RequestBody UserRequestDTO userRequest) {  // Changed from RegisterDTO to UserRequestDTO
        try {
            log.info("Registration attempt for email: {}", userRequest.getEmail());

            UserDTO userDTO = userService.registerUser(userRequest);

            log.info("Registration successful for user: {}", userDTO.getEmail());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDTO.success("Registration successful", userDTO));

        } catch (Exception e) {
            log.error("Registration failed for email: {}", userRequest.getEmail(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDTO.error("Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponseDTO<AuthResponseDTO>> refreshToken(@RequestBody RefreshTokenRequestDTO request) {
        try {
            String refreshToken = request.getRefreshToken();

            // Validate refresh token
            if (jwtService.isTokenExpired(refreshToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponseDTO.error("Refresh token expired"));
            }

            String username = jwtService.extractUsername(refreshToken);
            String newJwtToken = jwtService.generateToken(username);
            String newRefreshToken = jwtService.generateRefreshToken(username);

            // Get user info
            UserDTO userDTO = userService.getUserByEmail(username);

            AuthResponseDTO response = AuthResponseDTO.builder()
                    .token(newJwtToken)
                    .refreshToken(newRefreshToken)
                    .user(userDTO)
                    .build();

            return ResponseEntity.ok(ApiResponseDTO.success("Token refreshed", response));

        } catch (Exception e) {
            log.error("Token refresh failed", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponseDTO.error("Invalid refresh token"));
        }
    }

    @PostMapping("/api-key/generate")
    public ResponseEntity<ApiResponseDTO<ApiKeyResponseDTO>> generateApiKey(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody ApiKeyRequestDTO request) {

        try {
            // Extract user ID from JWT token
            String token = authHeader.replace("Bearer ", "");
            String email = jwtService.extractUsername(token);

            log.info("Generating API key for user: {}", email);

            // Get user ID from database
            Long userId = userService.getUserIdByEmail(email);

            if (userId == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponseDTO.error("User not found"));
            }

            String apiKey = apiKeyService.generateApiKey(
                    userId.toString(),
                    request.getKeyName(),
                    request.getDaysValid()
            );

            ApiKeyResponseDTO response = ApiKeyResponseDTO.builder()
                    .apiKey(apiKey)
                    .keyName(request.getKeyName())
                    .userId(userId)
                    .expiresInDays(request.getDaysValid())
                    .build();

            log.info("API key generated for user ID: {}", userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDTO.success("API key generated", response));

        } catch (Exception e) {
            log.error("Failed to generate API key", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponseDTO.error("Failed to generate API key: " + e.getMessage()));
        }
    }

    @PostMapping("/api-key/revoke")
    public ResponseEntity<ApiResponseDTO<Void>> revokeApiKey(
            @RequestHeader("X-API-Key") String apiKey) {

        try {
            apiKeyService.revokeApiKey(apiKey);
            log.info("API key revoked: {}", apiKey.substring(0, Math.min(apiKey.length(), 10)) + "...");
            return ResponseEntity.ok(ApiResponseDTO.success("API key revoked", null));

        } catch (Exception e) {
            log.error("Failed to revoke API key", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponseDTO.error("Failed to revoke API key"));
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponseDTO<Void>> validateToken() {
        return ResponseEntity.ok(ApiResponseDTO.success("Token is valid", null));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponseDTO<UserDTO>> getCurrentUser(
            @RequestHeader("Authorization") String authHeader) {

        try {
            String token = authHeader.replace("Bearer ", "");
            String email = jwtService.extractUsername(token);

            UserDTO userDTO = userService.getUserByEmail(email);

            return ResponseEntity.ok(ApiResponseDTO.success("User retrieved", userDTO));

        } catch (Exception e) {
            log.error("Failed to get current user", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponseDTO.error("Invalid token"));
        }
    }
}
package com.mak.CurePointBackend.controllers;

import com.mak.CurePointBackend.domain.dto.*;
import com.mak.CurePointBackend.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.HashMap;
import java.sql.Statement;
import java.sql.Connection;
import javax.sql.DataSource;
import jakarta.persistence.EntityManager;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;
    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    // ========== AUTHENTICATION ==========

    /**
     * POST /api/users/register
     * Register a new user account
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<UserDTO>> registerUser(@Valid @RequestBody UserRequestDTO userRequest) {
        UserDTO userDTO = userService.registerUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("User registered successfully", userDTO));
    }

    /**
     * POST /api/users/login
     * Authenticate existing user
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO<UserDTO>> loginUser(@Valid @RequestBody LoginDTO loginDTO) {
        UserDTO userDTO = userService.loginUser(loginDTO);
        return ResponseEntity.ok(ApiResponseDTO.success("Login successful", userDTO));
    }

    /**
     * POST /api/users/logout
     * Logout user (placeholder for future JWT implementation)
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDTO<Void>> logoutUser() {
        // In future, you can invalidate JWT token here
        return ResponseEntity.ok(ApiResponseDTO.success("Logged out successfully", null));
    }

    // ========== USER PROFILE & MANAGEMENT ==========

    /**
     * GET /api/users/{id}
     * Get basic user information by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<UserDTO>> getUserById(@PathVariable Long id) {
        UserDTO userDTO = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponseDTO.success(userDTO));
    }

    /**
     * GET /api/users/{id}/profile
     * Get complete user profile with all relationships
     */
    @GetMapping("/{id}/profile")
    public ResponseEntity<ApiResponseDTO<UserProfileDTO>> getUserProfile(@PathVariable Long id) {
        UserProfileDTO profile = userService.getUserProfile(id);
        return ResponseEntity.ok(ApiResponseDTO.success(profile));
    }

    /**
     * GET /api/users
     * Get list of all users (Admin function)
     */
    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<UserDTO>>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponseDTO.success(users));
    }


    /**
     * GET /api/users/search
     * Search users by name or email
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponseDTO<List<UserDTO>>> searchUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email) {

        List<UserDTO> users;

        if (email != null && !email.isEmpty()) {
            // Search by exact email match
            users = userService.searchUsersByEmail(email);
        } else if (name != null && !name.isEmpty()) {
            // Search by name (partial match)
            users = userService.searchUsersByName(name);
        } else {
            // No parameters provided - return empty list or all users based on your needs
            users = Collections.emptyList(); // Or userService.getAllUsers() if you want all
        }

        return ResponseEntity.ok(ApiResponseDTO.success(users));
    }



    /**
     * PUT /api/users/{id}
     * Update user information
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<UserDTO>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequestDTO userRequest) {
        UserDTO userDTO = userService.updateUser(id, userRequest);
        return ResponseEntity.ok(ApiResponseDTO.success("User updated successfully", userDTO));
    }

    /**
     * PATCH /api/users/{id}/password
     * Change user password
     */
    @PatchMapping("/{id}/password")
    public ResponseEntity<ApiResponseDTO<Void>> changePassword(
            @PathVariable Long id,
            @RequestBody PasswordChangeDTO passwordChange) {
        // Note: Create PasswordChangeDTO with oldPassword, newPassword
        // You need to implement this in service
        return ResponseEntity.ok(ApiResponseDTO.success("Password changed successfully", null));
    }

    @PostMapping("/fix-database-column")
    public ResponseEntity<Map<String, Object>> fixDatabaseColumn() {
        Map<String, Object> response = new HashMap<>();

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            // 1. First, check if we can query the gmail column
            String testQuery = "SELECT gmail FROM users LIMIT 1";
            try {
                statement.executeQuery(testQuery);
                response.put("gmailColumnExists", true);
            } catch (Exception e) {
                response.put("gmailColumnExists", false);
                response.put("gmailColumnError", e.getMessage());
            }

            // 2. Check if email column exists
            String checkEmailQuery = "SELECT column_name FROM information_schema.columns " +
                    "WHERE table_name = 'users' AND column_name = 'email'";
            var emailResult = statement.executeQuery(checkEmailQuery);
            boolean emailColumnExists = emailResult.next();
            response.put("emailColumnExists", emailColumnExists);

            // 3. If gmail exists but email doesn't, rename the column
            if ((Boolean) response.get("gmailColumnExists") && !emailColumnExists) {
                // Rename gmail to email
                String renameSql = "ALTER TABLE users RENAME COLUMN gmail TO email";
                statement.execute(renameSql);
                response.put("renamed", true);
                response.put("message", "Successfully renamed 'gmail' to 'email'");

                // Now update your UserEntity.java to use @Column(name = "email")
                response.put("nextStep", "Update UserEntity.java: Change @Column(name = 'gmail') to @Column(name = 'email')");
            } else if (emailColumnExists) {
                response.put("message", "Email column already exists");
            } else {
                response.put("message", "Could not find gmail column to rename");
            }

        } catch (Exception e) {
            response.put("error", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/auth/me
     * Get current user info from token
     */

    @GetMapping("/check-columns")
    public ResponseEntity<Map<String, Object>> checkColumns() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Check what columns actually exist
            String query = "SELECT column_name, data_type, is_nullable " +
                    "FROM information_schema.columns " +
                    "WHERE table_name = 'users' " +
                    "ORDER BY ordinal_position";

            List<Map<String, Object>> columns = jdbcTemplate.queryForList(query);
            response.put("columns", columns);

            // Check if email or gmail column exists
            boolean hasEmail = columns.stream()
                    .anyMatch(col -> "email".equalsIgnoreCase((String) col.get("column_name")));
            boolean hasGmail = columns.stream()
                    .anyMatch(col -> "gmail".equalsIgnoreCase((String) col.get("column_name")));

            response.put("hasEmailColumn", hasEmail);
            response.put("hasGmailColumn", hasGmail);

            // Get sample data to see column values
            if (hasGmail) {
                String sampleQuery = "SELECT userid, name, gmail FROM users LIMIT 5";
                List<Map<String, Object>> sampleData = jdbcTemplate.queryForList(sampleQuery);
                response.put("sampleData", sampleData);
            }

        } catch (Exception e) {
            response.put("error", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/users/{id}
     * Delete user account
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponseDTO.success("User deleted successfully", null));
    }

    // ========== USER ILLNESS MANAGEMENT ==========

    /**
     * POST /api/users/illnesses
     * Link an illness to a user
     */
    @PostMapping("/illnesses")
    public ResponseEntity<ApiResponseDTO<UserIllnessDTO>> addIllnessToUser(
            @Valid @RequestBody UserIllnessRequestDTO request) {
        UserIllnessDTO dto = userService.addIllnessToUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Illness added to user", dto));
    }

    /**
     * GET /api/users/{userId}/illnesses
     * Get all illnesses for a specific user
     */
    @GetMapping("/{userId}/illnesses")
    public ResponseEntity<ApiResponseDTO<List<UserIllnessDTO>>> getUserIllnesses(@PathVariable Long userId) {
        List<UserIllnessDTO> illnesses = userService.getUserIllnesses(userId);
        return ResponseEntity.ok(ApiResponseDTO.success(illnesses));
    }

    /**
     * GET /api/users/illnesses/{userIllnessId}
     * Get specific user-illness relationship
     */
    @GetMapping("/illnesses/{userIllnessId}")
    public ResponseEntity<ApiResponseDTO<UserIllnessDTO>> getUserIllnessById(@PathVariable Long userIllnessId) {
        // Note: You need to implement this in service
        // Get IllnessUserEntity by ID and convert to DTO
        return ResponseEntity.ok(ApiResponseDTO.success(null));
    }

    /**
     * PUT /api/users/illnesses/{userIllnessId}
     * Update user-illness relationship (e.g., add severity, notes)
     */
    @PutMapping("/illnesses/{userIllnessId}")
    public ResponseEntity<ApiResponseDTO<UserIllnessDTO>> updateUserIllness(
            @PathVariable Long userIllnessId,
            @RequestBody UserIllnessUpdateDTO updateDTO) {
        // Note: Create UserIllnessUpdateDTO for additional fields
        return ResponseEntity.ok(ApiResponseDTO.success("Illness updated successfully", null));
    }

    /**
     * DELETE /api/users/illnesses/{userIllnessId}
     * Remove an illness from a user
     */
    @DeleteMapping("/illnesses/{userIllnessId}")
    public ResponseEntity<ApiResponseDTO<Void>> removeIllnessFromUser(@PathVariable Long userIllnessId) {
        userService.removeIllnessFromUser(userIllnessId);
        return ResponseEntity.ok(ApiResponseDTO.success("Illness removed from user", null));
    }

    // ========== USER ALLERGY MANAGEMENT ==========

    /**
     * POST /api/users/allergies
     * Link an allergy to a user
     */
    @PostMapping("/allergies")
    public ResponseEntity<ApiResponseDTO<UserAllergieDTO>> addAllergieToUser(
            @Valid @RequestBody UserAllergieRequestDTO request) {
        UserAllergieDTO dto = userService.addAllergieToUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Allergy added to user", dto));
    }

    /**
     * GET /api/users/{userId}/allergies
     * Get all allergies for a specific user
     */
    @GetMapping("/{userId}/allergies")
    public ResponseEntity<ApiResponseDTO<List<UserAllergieDTO>>> getUserAllergies(@PathVariable Long userId) {
        List<UserAllergieDTO> allergies = userService.getUserAllergies(userId);
        return ResponseEntity.ok(ApiResponseDTO.success(allergies));
    }

    /**
     * GET /api/users/allergies/{userAllergieId}
     * Get specific user-allergy relationship
     */
    @GetMapping("/allergies/{userAllergieId}")
    public ResponseEntity<ApiResponseDTO<UserAllergieDTO>> getUserAllergieById(@PathVariable Long userAllergieId) {
        // Note: You need to implement this in service
        return ResponseEntity.ok(ApiResponseDTO.success(null));
    }

    /**
     * PUT /api/users/allergies/{userAllergieId}
     * Update user-allergy relationship (e.g., add severity, notes)
     */
    @PutMapping("/allergies/{userAllergieId}")
    public ResponseEntity<ApiResponseDTO<UserAllergieDTO>> updateUserAllergie(
            @PathVariable Long userAllergieId,
            @RequestBody UserAllergieUpdateDTO updateDTO) {
        // Note: Create UserAllergieUpdateDTO for additional fields
        return ResponseEntity.ok(ApiResponseDTO.success("Allergy updated successfully", null));
    }

    /**
     * DELETE /api/users/allergies/{userAllergieId}
     * Remove an allergy from a user
     */
    @DeleteMapping("/allergies/{userAllergieId}")
    public ResponseEntity<ApiResponseDTO<Void>> removeAllergieFromUser(@PathVariable Long userAllergieId) {
        userService.removeAllergieFromUser(userAllergieId);
        return ResponseEntity.ok(ApiResponseDTO.success("Allergy removed from user", null));
    }

    // ========== USER RESPONSES ==========

    /**
     * GET /api/users/{userId}/responses
     * Get all responses for a specific user
     */
    @GetMapping("/{userId}/responses")
    public ResponseEntity<ApiResponseDTO<List<ResponseDTO>>> getUserResponses(@PathVariable Long userId) {
        // Note: You need ResponseService for this
        return ResponseEntity.ok(ApiResponseDTO.success(null));
    }

    /**
     * GET /api/users/{userId}/responses/count
     * Get count of responses for a user
     */
    @GetMapping("/{userId}/responses/count")
    public ResponseEntity<ApiResponseDTO<Long>> getUserResponseCount(@PathVariable Long userId) {
        // Note: You need ResponseService for this
        return ResponseEntity.ok(ApiResponseDTO.success(0L));
    }

    // ========== USER STATISTICS & ANALYTICS ==========

    /**
     * GET /api/users/{userId}/stats
     * Get user statistics (total illnesses, allergies, responses)
     */
    @GetMapping("/{userId}/stats")
    public ResponseEntity<ApiResponseDTO<UserStatsDTO>> getUserStats(@PathVariable Long userId) {
        // Note: Create UserStatsDTO and implement in service
        return ResponseEntity.ok(ApiResponseDTO.success(null));
    }

    /**
     * GET /api/users/{userId}/health-summary
     * Get comprehensive health summary
     */
    @GetMapping("/{userId}/health-summary")
    public ResponseEntity<ApiResponseDTO<HealthSummaryDTO>> getHealthSummary(@PathVariable Long userId) {
        // Note: Create HealthSummaryDTO and implement in service
        return ResponseEntity.ok(ApiResponseDTO.success(null));
    }

    // ========== BULK OPERATIONS ==========

    /**
     * POST /api/users/{userId}/illnesses/bulk
     * Add multiple illnesses to user at once
     */
    @PostMapping("/{userId}/illnesses/bulk")
    public ResponseEntity<ApiResponseDTO<List<UserIllnessDTO>>> addIllnessesBulk(
            @PathVariable Long userId,
            @RequestBody List<Long> illnessIds) {
        // Note: Implement bulk add in service
        return ResponseEntity.ok(ApiResponseDTO.success(null));
    }

    /**
     * POST /api/users/{userId}/allergies/bulk
     * Add multiple allergies to user at once
     */
    @PostMapping("/{userId}/allergies/bulk")
    public ResponseEntity<ApiResponseDTO<List<UserAllergieDTO>>> addAllergiesBulk(
            @PathVariable Long userId,
            @RequestBody List<Long> allergyIds) {
        // Note: Implement bulk add in service
        return ResponseEntity.ok(ApiResponseDTO.success(null));
    }
}
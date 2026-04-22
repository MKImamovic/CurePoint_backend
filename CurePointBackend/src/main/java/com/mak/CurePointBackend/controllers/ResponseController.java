package com.mak.CurePointBackend.controllers;

import com.mak.CurePointBackend.domain.dto.ApiResponseDTO;
import com.mak.CurePointBackend.domain.dto.ResponseDTO;
import com.mak.CurePointBackend.domain.dto.ResponseRequestDTO;
import com.mak.CurePointBackend.services.ResponseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/responses")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ResponseController {

    private final ResponseService responseService;

    /**
     * POST /api/responses
     * Create a new health response
     */
    @PostMapping
    public ResponseEntity<ApiResponseDTO<ResponseDTO>> createResponse(
            @Valid @RequestBody ResponseRequestDTO responseRequest) {
        ResponseDTO responseDTO = responseService.createResponse(responseRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Response created successfully", responseDTO));
    }

    /**
     * GET /api/responses/{id}
     * Get a specific response by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ResponseDTO>> getResponseById(@PathVariable Long id) {
        ResponseDTO responseDTO = responseService.getResponseById(id);
        return ResponseEntity.ok(ApiResponseDTO.success(responseDTO));
    }

    /**
     * GET /api/responses
     * Get all responses (admin function)
     */
    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<ResponseDTO>>> getAllResponses() {
        List<ResponseDTO> responses = responseService.getAllResponses();
        return ResponseEntity.ok(ApiResponseDTO.success(responses));
    }

    /**
     * GET /api/responses/user/{userId}
     * Get all responses for a specific user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponseDTO<List<ResponseDTO>>> getUserResponses(@PathVariable Long userId) {
        List<ResponseDTO> responses = responseService.getUserResponses(userId);
        return ResponseEntity.ok(ApiResponseDTO.success(responses));
    }

    /**
     * GET /api/responses/user/{userId}/count
     * Get count of responses for a user
     */
    @GetMapping("/user/{userId}/count")
    public ResponseEntity<ApiResponseDTO<Long>> getUserResponseCount(@PathVariable Long userId) {
        Long count = responseService.countUserResponses(userId);
        return ResponseEntity.ok(ApiResponseDTO.success(count));
    }

    /**
     * PUT /api/responses/{id}
     * Update a response
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ResponseDTO>> updateResponse(
            @PathVariable Long id,
            @Valid @RequestBody ResponseRequestDTO responseRequest) {
        ResponseDTO responseDTO = responseService.updateResponse(id, responseRequest);
        return ResponseEntity.ok(ApiResponseDTO.success("Response updated successfully", responseDTO));
    }

    /**
     * DELETE /api/responses/{id}
     * Delete a response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteResponse(@PathVariable Long id) {
        responseService.deleteResponse(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Response deleted successfully", null));
    }

    /**
     * GET /api/responses/recent/{userId}
     * Get recent responses for a user
     */
    @GetMapping("/recent/{userId}")
    public ResponseEntity<ApiResponseDTO<List<ResponseDTO>>> getRecentResponses(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        List<ResponseDTO> responses = responseService.getRecentResponses(userId, limit);
        return ResponseEntity.ok(ApiResponseDTO.success(responses));
    }

    /**
     * GET /api/responses/search
     * Search responses by content
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponseDTO<List<ResponseDTO>>> searchResponses(
            @RequestParam(required = false) String keyword) {
        List<ResponseDTO> responses = responseService.searchResponses(keyword);
        return ResponseEntity.ok(ApiResponseDTO.success(responses));
    }

    // Optional: Add more endpoints

    /**
     * GET /api/responses/user/{userId}/latest
     * Get the latest response for a user
     */
    @GetMapping("/user/{userId}/latest")
    public ResponseEntity<ApiResponseDTO<ResponseDTO>> getLatestResponse(@PathVariable Long userId) {
        // You need to add getLatestUserResponse() to your ResponseService
        // ResponseDTO latest = responseService.getLatestUserResponse(userId);
        List<ResponseDTO> recent = responseService.getRecentResponses(userId, 1);
        if (recent.isEmpty()) {
            return ResponseEntity.ok(ApiResponseDTO.success("No responses found", null));
        }
        return ResponseEntity.ok(ApiResponseDTO.success(recent.get(0)));
    }
}
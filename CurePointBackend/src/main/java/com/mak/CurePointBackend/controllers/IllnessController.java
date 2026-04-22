package com.mak.CurePointBackend.controllers;

import com.mak.CurePointBackend.domain.dto.ApiResponseDTO;
import com.mak.CurePointBackend.domain.dto.IllnessDTO;
import com.mak.CurePointBackend.services.IllnessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/illnesses")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class IllnessController {

    private final IllnessService illnessService;
    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint() {
        return ResponseEntity.ok("Illness controller is working!");
    }

    /**
     * GET /api/illnesses/search?name={partialName}
     * Search illnesses by partial name match (case-insensitive)
     * Example: /api/illnesses/search?name=fl will match "Influenca", "Groznica", etc.
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponseDTO<List<IllnessDTO>>> searchIllnessesByName(
            @RequestParam(value = "name", required = false) String partialName) {

        if (partialName == null || partialName.trim().isEmpty()) {
            return ResponseEntity.ok(ApiResponseDTO.success(Collections.emptyList()));
        }

        List<IllnessDTO> illnesses = illnessService.searchIllnessesByName(partialName.trim());
        return ResponseEntity.ok(ApiResponseDTO.success(illnesses));
    }

    /**
     * GET /api/illnesses/search/contains?name={partialName}
     * Alternative endpoint with more explicit name
     */
    @GetMapping("/search/contains")
    public ResponseEntity<ApiResponseDTO<List<IllnessDTO>>> searchIllnessesContainingName(
            @RequestParam(value = "name") String partialName) {

        List<IllnessDTO> illnesses = illnessService.searchIllnessesByName(partialName.trim());
        return ResponseEntity.ok(ApiResponseDTO.success(illnesses));
    }
}

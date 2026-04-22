package com.mak.CurePointBackend.controllers;

import com.mak.CurePointBackend.domain.dto.CreateMedicineRequestDTO;
import com.mak.CurePointBackend.domain.dto.MedicineResponseDTO;
import com.mak.CurePointBackend.domain.dto.ToggleReminderRequestDTO;
import com.mak.CurePointBackend.services.impl.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    @PostMapping
    public ResponseEntity<MedicineResponseDTO> createMedicine(
            @PathVariable Long userId,
            @Valid @RequestBody CreateMedicineRequestDTO request) {
        MedicineResponseDTO response = medicineService.createMedicine(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<MedicineResponseDTO>> getUserMedicines(
            @PathVariable Long userId) {
        List<MedicineResponseDTO> medicines = medicineService.getMedicinesByUser(userId);
        return ResponseEntity.ok(medicines);
    }

    @GetMapping("/{medicineId}")
    public ResponseEntity<MedicineResponseDTO> getMedicine(
            @PathVariable Long userId,
            @PathVariable Long medicineId) {
        MedicineResponseDTO medicine = medicineService.getMedicineById(userId, medicineId);
        return ResponseEntity.ok(medicine);
    }

    @PatchMapping("/{medicineId}/reminder")
    public ResponseEntity<MedicineResponseDTO> toggleReminder(
            @PathVariable Long userId,
            @PathVariable Long medicineId,
            @Valid @RequestBody ToggleReminderRequestDTO request) {
        MedicineResponseDTO updatedMedicine = medicineService.toggleReminder(userId, medicineId, request);
        return ResponseEntity.ok(updatedMedicine);
    }

    @DeleteMapping("/{medicineId}")
    public ResponseEntity<Void> deleteMedicine(
            @PathVariable Long userId,
            @PathVariable Long medicineId) {
        medicineService.deleteMedicine(userId, medicineId);
        return ResponseEntity.noContent().build();
    }
}
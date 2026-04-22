package com.mak.CurePointBackend.services.impl;

import com.mak.CurePointBackend.domain.dto.CreateMedicineRequestDTO;
import com.mak.CurePointBackend.domain.dto.MedicineResponseDTO;
import com.mak.CurePointBackend.domain.dto.ToggleReminderRequestDTO;
import com.mak.CurePointBackend.domain.entities.MedicineEntity;
import com.mak.CurePointBackend.domain.entities.UserEntity;
import com.mak.CurePointBackend.repositories.MedicineRepository;
import com.mak.CurePointBackend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    @Transactional
    public MedicineResponseDTO createMedicine(Long userId, CreateMedicineRequestDTO request) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        MedicineEntity medicine = MedicineEntity.builder()
                .name(request.getName())
                .dosage(request.getDosage())
                .perDay(request.getPerDay())
                .remindersEnabled(request.getRemindersEnabled())
                .user(user)
                .build();

        if (request.getTimes() != null && !request.getTimes().isEmpty()) {
            medicine.setTimesList(request.getTimes());
        }

        MedicineEntity savedMedicine = medicineRepository.save(medicine);
        user.addMedicine(savedMedicine); // Update user's list

        return mapToDTO(savedMedicine);
    }
    @Transactional
    public MedicineResponseDTO toggleReminder(Long userId, Long medicineId, ToggleReminderRequestDTO request) {
        MedicineEntity medicine = medicineRepository.findByIdAndUserUserId(medicineId, userId)
                .orElseThrow(() -> new RuntimeException(
                        "Medicine not found with id: " + medicineId + " for user: " + userId));

        medicine.setRemindersEnabled(request.getRemindersEnabled());
        MedicineEntity updatedMedicine = medicineRepository.save(medicine);

        return mapToDTO(updatedMedicine);
    }

    public List<MedicineResponseDTO> getMedicinesByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        return medicineRepository.findByUserUserId(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public MedicineResponseDTO getMedicineById(Long userId, Long medicineId) {
        MedicineEntity medicine = medicineRepository.findByIdAndUserUserId(medicineId, userId)
                .orElseThrow(() -> new RuntimeException(
                        "Medicine not found with id: " + medicineId + " for user: " + userId));

        return mapToDTO(medicine);
    }

    @Transactional
    public void deleteMedicine(Long userId, Long medicineId) {
        if (!medicineRepository.existsByIdAndUserUserId(medicineId, userId)) {
            throw new RuntimeException(
                    "Medicine not found with id: " + medicineId + " for user: " + userId);
        }
        medicineRepository.deleteByIdAndUserUserId(medicineId, userId);
    }

    private MedicineResponseDTO mapToDTO(MedicineEntity medicine) {
        return MedicineResponseDTO.builder()
                .id(medicine.getId())
                .name(medicine.getName())
                .dosage(medicine.getDosage())
                .perDay(medicine.getPerDay())
                .times(medicine.getTimesList())
                .remindersEnabled(medicine.getRemindersEnabled())
                .createdAt(medicine.getCreatedAt())
                .userId(medicine.getUser().getUserId())
                .build();
    }
}

package com.mak.CurePointBackend.services;

import com.mak.CurePointBackend.domain.dto.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface UserService {

    // User Management Operations
    UserDTO registerUser(UserRequestDTO userRequest);
    UserDTO loginUser(LoginDTO loginDTO);
    UserDTO getUserById(Long userId);
    UserProfileDTO getUserProfile(Long userId);
    List<UserDTO> getAllUsers();
    UserDTO updateUser(Long userId, UserRequestDTO userRequest);
    void deleteUser(Long userId);
    boolean existsByEmail(String email);

    // Add these missing methods:
    UserDTO getUserByEmail(String email);
    Long getUserIdByEmail(String email);

    // UserIllness Operations
    UserIllnessDTO addIllnessToUser(UserIllnessRequestDTO request);
    List<UserIllnessDTO> getUserIllnesses(Long userId);
    Optional<UserIllnessDTO> getUserIllnessById(Long userIllnessId);
    UserIllnessDTO updateUserIllness(Long userIllnessId, UserIllnessUpdateDTO updateDTO);
    void removeIllnessFromUser(Long userIllnessId);
    List<UserIllnessDTO> addIllnessesBulk(Long userId, List<Long> illnessIds);

    // UserAllergie Operations
    UserAllergieDTO addAllergieToUser(UserAllergieRequestDTO request);
    List<UserAllergieDTO> getUserAllergies(Long userId);
    Optional<UserAllergieDTO> getUserAllergieById(Long userAllergieId);
    UserAllergieDTO updateUserAllergie(Long userAllergieId, UserAllergieUpdateDTO updateDTO);
    void removeAllergieFromUser(Long userAllergieId);
    List<UserAllergieDTO> addAllergiesBulk(Long userId, List<Long> allergyIds);

    // User Statistics & Analytics
    UserStatsDTO getUserStats(Long userId);
    HealthSummaryDTO getHealthSummary(Long userId);
    List<UserDTO> searchUsersByEmail(String email);
    List<UserDTO> searchUsersByName(String name);
}
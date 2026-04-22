package com.mak.CurePointBackend.services.impl;

import com.mak.CurePointBackend.domain.entities.*;
import com.mak.CurePointBackend.domain.dto.*;
import com.mak.CurePointBackend.repositories.*;
import com.mak.CurePointBackend.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final IllnessUserRepository illnessUserRepository;
    private final AllergieUserRepository allergieUserRepository;
    private final ResponseRepository responseRepository;
    private final IllnessRepository illnessRepository;
    private final AllergieRepository allergieRepository;
    private final PasswordEncoder passwordEncoder; // Add this

    @Override
    @Transactional
    public UserDTO registerUser(UserRequestDTO userRequest) {
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        UserEntity user = UserEntity.builder()
                .name(userRequest.getName())
                .surname(userRequest.getSurname())
                .email(userRequest.getEmail())
                .password(passwordEncoder.encode(userRequest.getPassword())) // Encode password
                .birthDate(userRequest.getBirthDate())
                .sex(userRequest.getSex())
                .height(userRequest.getHeight())
                .weight(userRequest.getWeight())
                .build();

        UserEntity savedUser = userRepository.save(user);
        return convertToUserDTO(savedUser);
    }

    @Override
    public UserDTO loginUser(LoginDTO loginDTO) {
        UserEntity user = userRepository.findByEmail(loginDTO.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify password using password encoder
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return convertToUserDTO(user);
    }

    @Override
    public UserDTO getUserById(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToUserDTO(user);
    }

    @Override
    public UserProfileDTO getUserProfile(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get user illnesses
        List<UserIllnessDTO> illnesses = illnessUserRepository.findByUser(user).stream()
                .map(this::convertToUserIllnessDTO)
                .collect(Collectors.toList());

        // Get user allergies
        List<UserAllergieDTO> allergies = allergieUserRepository.findByUser(user).stream()
                .map(this::convertToUserAllergieDTO)
                .collect(Collectors.toList());

        // Get user responses
        List<ResponseDTO> responses = responseRepository.findByUser(user).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());

        return UserProfileDTO.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .surname(user.getSurname())
                .email(user.getEmail())
                .birthDate(user.getBirthDate())
                .sex(user.getSex())
                .height(user.getHeight())
                .weight(user.getWeight())
                .illnesses(illnesses)
                .allergies(allergies)
                .responses(responses)
                .build();
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long userId, UserRequestDTO userRequest) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setName(userRequest.getName());
        user.setSurname(userRequest.getSurname());

        // Only update password if provided (not null/empty)
        if (userRequest.getPassword() != null && !userRequest.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        user.setBirthDate(userRequest.getBirthDate());
        user.setSex(userRequest.getSex());
        user.setHeight(userRequest.getHeight());
        user.setWeight(userRequest.getWeight());

        UserEntity updatedUser = userRepository.save(user);
        return convertToUserDTO(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(userId);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public UserIllnessDTO addIllnessToUser(UserIllnessRequestDTO request) {
        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        IllnessEntity illness = illnessRepository.findById(request.getIllnessId())
                .orElseThrow(() -> new RuntimeException("Illness not found"));

        if (illnessUserRepository.existsByUserAndIllness(user, illness)) {
            throw new RuntimeException("User already has this illness");
        }

        IllnessUserEntity illnessUser = IllnessUserEntity.builder()
                .user(user)
                .illness(illness)
                .build();

        IllnessUserEntity saved = illnessUserRepository.save(illnessUser);
        return convertToUserIllnessDTO(saved);
    }

    @Override
    public List<UserIllnessDTO> getUserIllnesses(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return illnessUserRepository.findByUser(user).stream()
                .map(this::convertToUserIllnessDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<UserIllnessDTO> getUserIllnessById(Long userIllnessId) {
        return illnessUserRepository.findById(userIllnessId)
                .map(this::convertToUserIllnessDTO);
    }

    @Override
    @Transactional
    public UserIllnessDTO updateUserIllness(Long userIllnessId, UserIllnessUpdateDTO updateDTO) {
        IllnessUserEntity illnessUser = illnessUserRepository.findById(userIllnessId)
                .orElseThrow(() -> new RuntimeException("User-illness relationship not found"));

        // You can add more fields to IllnessUserEntity and update them here
        // For now, we'll just return the existing entity

        IllnessUserEntity updated = illnessUserRepository.save(illnessUser);
        return convertToUserIllnessDTO(updated);
    }

    @Override
    @Transactional
    public void removeIllnessFromUser(Long userIllnessId) {
        if (!illnessUserRepository.existsById(userIllnessId)) {
            throw new RuntimeException("User-illness link not found");
        }
        illnessUserRepository.deleteById(userIllnessId);
    }

    @Override
    @Transactional
    public List<UserIllnessDTO> addIllnessesBulk(Long userId, List<Long> illnessIds) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return illnessIds.stream()
                .map(illnessId -> {
                    IllnessEntity illness = illnessRepository.findById(illnessId)
                            .orElseThrow(() -> new RuntimeException("Illness not found with ID: " + illnessId));

                    if (!illnessUserRepository.existsByUserAndIllness(user, illness)) {
                        IllnessUserEntity illnessUser = IllnessUserEntity.builder()
                                .user(user)
                                .illness(illness)
                                .build();

                        IllnessUserEntity saved = illnessUserRepository.save(illnessUser);
                        return convertToUserIllnessDTO(saved);
                    }
                    return null; // Already exists
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserAllergieDTO addAllergieToUser(UserAllergieRequestDTO request) {
        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        AllergieEntity allergie = allergieRepository.findById(request.getAllergyId())
                .orElseThrow(() -> new RuntimeException("Allergy not found"));

        if (allergieUserRepository.existsByUserAndAllergie(user, allergie)) {
            throw new RuntimeException("User already has this allergy");
        }

        AllergieUserEntity allergieUser = AllergieUserEntity.builder()
                .user(user)
                .allergie(allergie)
                .build();

        AllergieUserEntity saved = allergieUserRepository.save(allergieUser);
        return convertToUserAllergieDTO(saved);
    }

    @Override
    public List<UserAllergieDTO> getUserAllergies(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return allergieUserRepository.findByUser(user).stream()
                .map(this::convertToUserAllergieDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<UserAllergieDTO> getUserAllergieById(Long userAllergieId) {
        return allergieUserRepository.findById(userAllergieId)
                .map(this::convertToUserAllergieDTO);
    }

    @Override
    @Transactional
    public UserAllergieDTO updateUserAllergie(Long userAllergieId, UserAllergieUpdateDTO updateDTO) {
        AllergieUserEntity allergieUser = allergieUserRepository.findById(userAllergieId)
                .orElseThrow(() -> new RuntimeException("User-allergy relationship not found"));

        // You can add more fields to AllergieUserEntity and update them here
        // For now, we'll just return the existing entity

        AllergieUserEntity updated = allergieUserRepository.save(allergieUser);
        return convertToUserAllergieDTO(updated);
    }

    @Override
    @Transactional
    public void removeAllergieFromUser(Long userAllergieId) {
        if (!allergieUserRepository.existsById(userAllergieId)) {
            throw new RuntimeException("User-allergy link not found");
        }
        allergieUserRepository.deleteById(userAllergieId);
    }

    @Override
    @Transactional
    public List<UserAllergieDTO> addAllergiesBulk(Long userId, List<Long> allergyIds) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return allergyIds.stream()
                .map(allergyId -> {
                    AllergieEntity allergie = allergieRepository.findById(allergyId)
                            .orElseThrow(() -> new RuntimeException("Allergy not found with ID: " + allergyId));

                    if (!allergieUserRepository.existsByUserAndAllergie(user, allergie)) {
                        AllergieUserEntity allergieUser = AllergieUserEntity.builder()
                                .user(user)
                                .allergie(allergie)
                                .build();

                        AllergieUserEntity saved = allergieUserRepository.save(allergieUser);
                        return convertToUserAllergieDTO(saved);
                    }
                    return null; // Already exists
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    @Override
    public UserStatsDTO getUserStats(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        long illnessCount = illnessUserRepository.findByUser(user).size();
        long allergyCount = allergieUserRepository.findByUser(user).size();
        long responseCount = responseRepository.findByUser(user).size();

        // Calculate average response length
        double avgResponseLength = responseRepository.findByUser(user).stream()
                .mapToInt(response -> response.getResponseValue().length())
                .average()
                .orElse(0.0);

        return UserStatsDTO.builder()
                .userId(user.getUserId())
                .userName(user.getName() + " " + user.getSurname())
                .totalResponses((int) responseCount)
                .totalIllnesses((int) illnessCount)
                .totalAllergies((int) allergyCount)
                .averageResponseLength((int) avgResponseLength)
                .build();
    }

    @Override
    public HealthSummaryDTO getHealthSummary(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDTO userInfo = convertToUserDTO(user);

        List<IllnessDTO> illnesses = illnessUserRepository.findByUser(user).stream()
                .map(illnessUser -> IllnessDTO.builder()
                        .illnessId(illnessUser.getIllness().getIllnessId())
                        .illnessName(illnessUser.getIllness().getIllnessName())
                        .build())
                .collect(Collectors.toList());

        List<AllergieDTO> allergies = allergieUserRepository.findByUser(user).stream()
                .map(allergieUser -> AllergieDTO.builder()
                        .allergyId(allergieUser.getAllergie().getAllergyId())
                        .allergyName(allergieUser.getAllergie().getAllergyName())
                        .build())
                .collect(Collectors.toList());

        List<ResponseDTO> recentResponses = responseRepository.findByUser(user).stream()
                .sorted((r1, r2) -> r2.getResponseDate().compareTo(r1.getResponseDate())) // Most recent first
                .limit(10) // Last 10 responses
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());

        return HealthSummaryDTO.builder()
                .userId(user.getUserId())
                .userInfo(userInfo)
                .illnesses(illnesses)
                .allergies(allergies)
                .recentResponses(recentResponses)
                .totalHealthConditions(illnesses.size() + allergies.size())
                .build();
    }

    // Helper conversion methods
    private UserDTO convertToUserDTO(UserEntity user) {
        return UserDTO.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .surname(user.getSurname())
                .email(user.getEmail())
                .birthDate(user.getBirthDate())
                .sex(user.getSex())
                .height(user.getHeight())
                .weight(user.getWeight())
                .build();
    }

    private UserIllnessDTO convertToUserIllnessDTO(IllnessUserEntity illnessUser) {
        return UserIllnessDTO.builder()
                .id(illnessUser.getId())
                .userId(illnessUser.getUser().getUserId())
                .userName(illnessUser.getUser().getName())
                .userEmail(illnessUser.getUser().getEmail())
                .illnessId(illnessUser.getIllness().getIllnessId())
                .illnessName(illnessUser.getIllness().getIllnessName())
                .createdAt(illnessUser.getCreatedAt())
                .build();
    }

    private UserAllergieDTO convertToUserAllergieDTO(AllergieUserEntity allergieUser) {
        return UserAllergieDTO.builder()
                .id(allergieUser.getId())
                .userId(allergieUser.getUser().getUserId())
                .allergyId(allergieUser.getAllergie().getAllergyId())
                .allergyName(allergieUser.getAllergie().getAllergyName())
                .createdAt(allergieUser.getCreatedAt())
                .build();
    }

    private ResponseDTO convertToResponseDTO(ResponseEntity response) {
        return ResponseDTO.builder()
                .responseId(response.getResponseId())
                .responseDate(response.getResponseDate())
                .responseValue(response.getResponseValue())
                .userId(response.getUser().getUserId())
                .userName(response.getUser().getName() + " " + response.getUser().getSurname())
                .build();
    }

    @Override
    public UserDTO getUserByEmail(String email) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        return convertToUserDTO(user);
    }

    @Override
    public Long getUserIdByEmail(String email) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        return user.getUserId();
    }
    @Override
    public List<UserDTO> searchUsersByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // DEBUG: Get all users to see what's in database
        List<UserEntity> allUsers = userRepository.findAll();
        System.out.println("=== DEBUG: Total users in DB: " + allUsers.size());

        for (UserEntity user : allUsers) {
            System.out.println("User ID: " + user.getUserId() +
                    ", Name: " + user.getName() +
                    ", Email field value: " + user.getEmail());
        }

        String searchEmail = email.trim().toLowerCase();

        // Filter manually to see what's happening
        List<UserEntity> matchingUsers = allUsers.stream()
                .filter(user -> {
                    String userEmail = user.getEmail();
                    boolean match = userEmail != null &&
                            userEmail.toLowerCase().contains(searchEmail);
                    System.out.println("Checking: " + userEmail + " contains " +
                            searchEmail + " = " + match);
                    return match;
                })
                .collect(Collectors.toList());

        System.out.println("=== DEBUG: Found " + matchingUsers.size() + " matching users");

        return matchingUsers.stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDTO> searchUsersByName(String name) {
        // Search by both name and surname
        return userRepository.findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCase(name, name)
                .stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
    }
}

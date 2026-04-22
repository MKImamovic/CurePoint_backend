package com.mak.CurePointBackend.services.impl;

import com.mak.CurePointBackend.services.IllnessService;
import com.mak.CurePointBackend.domain.dto.IllnessDTO;
import com.mak.CurePointBackend.domain.dto.IllnessRequestDTO;
import com.mak.CurePointBackend.domain.entities.IllnessEntity;
import com.mak.CurePointBackend.repositories.IllnessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IllnessServiceImpl implements IllnessService {

    private final IllnessRepository illnessRepository;

    @Override
    public List<IllnessDTO> searchIllnessesByName(String partialName) {
        // Use the simple repository method
        List<IllnessEntity> illnesses = illnessRepository.findByIllnessNameContainingIgnoreCase(partialName);

        return illnesses.stream()
                .map(entity -> new IllnessDTO(entity.getIllnessId(), entity.getIllnessName()))
                .collect(Collectors.toList());
    }

    @Override
    public IllnessDTO createIllness(IllnessRequestDTO illnessRequest) {
        // Check if illness already exists
        if (existsByIllnessName(illnessRequest.getIllnessName())) {
            throw new IllegalArgumentException("Illness already exists");
        }

        IllnessEntity entity = new IllnessEntity();
        entity.setIllnessName(illnessRequest.getIllnessName());

        IllnessEntity savedEntity = illnessRepository.save(entity);
        return new IllnessDTO(savedEntity.getIllnessId(), savedEntity.getIllnessName());
    }

    @Override
    public IllnessDTO getIllnessById(Long illnessId) {
        Optional<IllnessEntity> entity = illnessRepository.findById(illnessId);
        return entity.map(e -> new IllnessDTO(e.getIllnessId(), e.getIllnessName()))
                .orElseThrow(() -> new IllegalArgumentException("Illness not found"));
    }

    @Override
    public List<IllnessDTO> getAllIllnesses() {
        return illnessRepository.findAll()
                .stream()
                .map(entity -> new IllnessDTO(entity.getIllnessId(), entity.getIllnessName()))
                .collect(Collectors.toList());
    }

    @Override
    public IllnessDTO updateIllness(Long illnessId, IllnessRequestDTO illnessRequest) {
        IllnessEntity entity = illnessRepository.findById(illnessId)
                .orElseThrow(() -> new IllegalArgumentException("Illness not found"));

        entity.setIllnessName(illnessRequest.getIllnessName());
        IllnessEntity updatedEntity = illnessRepository.save(entity);

        return new IllnessDTO(updatedEntity.getIllnessId(), updatedEntity.getIllnessName());
    }

    @Override
    public void deleteIllness(Long illnessId) {
        if (!illnessRepository.existsById(illnessId)) {
            throw new IllegalArgumentException("Illness not found");
        }
        illnessRepository.deleteById(illnessId);
    }

    @Override
    public boolean existsByIllnessName(String illnessName) {
        return illnessRepository.findByIllnessName(illnessName).isPresent();
    }
}
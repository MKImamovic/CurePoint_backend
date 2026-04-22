package com.mak.CurePointBackend.services;

import com.mak.CurePointBackend.domain.dto.IllnessDTO;
import com.mak.CurePointBackend.domain.dto.IllnessRequestDTO;

import java.util.List;

public interface IllnessService {
    IllnessDTO createIllness(IllnessRequestDTO illnessRequest);
    IllnessDTO getIllnessById(Long illnessId);
    List<IllnessDTO> getAllIllnesses();
    IllnessDTO updateIllness(Long illnessId, IllnessRequestDTO illnessRequest);
    void deleteIllness(Long illnessId);
    boolean existsByIllnessName(String illnessName);
    List<IllnessDTO> searchIllnessesByName(String partialName);

}

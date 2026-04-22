package com.mak.CurePointBackend.services;

import com.mak.CurePointBackend.domain.dto.AllergieDTO;
import com.mak.CurePointBackend.domain.dto.AllergieRequestDTO;

import java.util.List;

public interface AllergieService {
    AllergieDTO createAllergie(AllergieRequestDTO allergieRequest);
    AllergieDTO getAllergieById(Long allergyId);
    List<AllergieDTO> getAllAllergies();
    AllergieDTO updateAllergie(Long allergyId, AllergieRequestDTO allergieRequest);
    void deleteAllergie(Long allergyId);
    boolean existsByAllergyName(String allergyName);
}

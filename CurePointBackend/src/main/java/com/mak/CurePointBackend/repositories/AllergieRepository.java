package com.mak.CurePointBackend.repositories;

import com.mak.CurePointBackend.domain.entities.AllergieEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AllergieRepository extends JpaRepository<AllergieEntity, Long> {
    Optional<AllergieEntity> findByAllergyName(String allergyName);
    boolean existsByAllergyName(String allergyName);
}
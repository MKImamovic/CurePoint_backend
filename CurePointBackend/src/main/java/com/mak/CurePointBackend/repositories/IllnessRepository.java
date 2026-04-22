package com.mak.CurePointBackend.repositories;

import com.mak.CurePointBackend.domain.entities.IllnessEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IllnessRepository extends JpaRepository<IllnessEntity, Long> {
    Optional<IllnessEntity> findByIllnessName(String illnessName);

    /**
     * Find illnesses where illness_name contains the given string (case-insensitive)
     * This uses JPA's automatic query generation - SIMPLE VERSION
     */
    List<IllnessEntity> findByIllnessNameContainingIgnoreCase(String partialName);
}
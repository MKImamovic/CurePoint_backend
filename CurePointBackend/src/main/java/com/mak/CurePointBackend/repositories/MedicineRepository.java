package com.mak.CurePointBackend.repositories;


import com.mak.CurePointBackend.domain.entities.MedicineEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<MedicineEntity, Long> {

    List<MedicineEntity> findByUserUserId(Long userId);

    Optional<MedicineEntity> findByIdAndUserUserId(Long id, Long userId);

    void deleteByIdAndUserUserId(Long id, Long userId);

    boolean existsByIdAndUserUserId(Long id, Long userId);

    List<MedicineEntity> findByRemindersEnabledTrue();
}

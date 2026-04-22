package com.mak.CurePointBackend.repositories;

import com.mak.CurePointBackend.domain.entities.IllnessUserEntity;
import com.mak.CurePointBackend.domain.entities.UserEntity;
import com.mak.CurePointBackend.domain.entities.IllnessEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface IllnessUserRepository extends JpaRepository<IllnessUserEntity, Long> {
    List<IllnessUserEntity> findByUser(UserEntity user);
    List<IllnessUserEntity> findByIllness(IllnessEntity illness);
    Optional<IllnessUserEntity> findByUserAndIllness(UserEntity user, IllnessEntity illness);
    boolean existsByUserAndIllness(UserEntity user, IllnessEntity illness);
}
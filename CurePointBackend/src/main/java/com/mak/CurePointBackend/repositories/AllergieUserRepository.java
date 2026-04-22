package com.mak.CurePointBackend.repositories;

import com.mak.CurePointBackend.domain.entities.AllergieUserEntity;
import com.mak.CurePointBackend.domain.entities.UserEntity;
import com.mak.CurePointBackend.domain.entities.AllergieEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AllergieUserRepository extends JpaRepository<AllergieUserEntity, Long> {
    List<AllergieUserEntity> findByUser(UserEntity user);
    List<AllergieUserEntity> findByAllergie(AllergieEntity allergie);
    Optional<AllergieUserEntity> findByUserAndAllergie(UserEntity user, AllergieEntity allergie);
    boolean existsByUserAndAllergie(UserEntity user, AllergieEntity allergie);
    List<AllergieUserEntity> findByUserUserId(Long userId);
}
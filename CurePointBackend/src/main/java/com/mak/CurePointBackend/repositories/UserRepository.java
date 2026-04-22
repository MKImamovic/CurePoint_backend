package com.mak.CurePointBackend.repositories;

import com.mak.CurePointBackend.domain.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
    boolean existsByEmail(String email);
    List<UserEntity> findByEmailContainingIgnoreCase(String email);
    List<UserEntity> findByEmailIgnoreCase(String email);
    List<UserEntity> findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCase(String name, String surname);
}
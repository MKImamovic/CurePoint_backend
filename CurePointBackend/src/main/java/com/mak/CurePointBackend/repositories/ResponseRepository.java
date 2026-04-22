package com.mak.CurePointBackend.repositories;

import com.mak.CurePointBackend.domain.entities.ResponseEntity;
import com.mak.CurePointBackend.domain.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ResponseRepository extends JpaRepository<ResponseEntity, Long> {
    List<ResponseEntity> findByUser(UserEntity user);
    List<ResponseEntity> findByUserUserId(Long userId);

    // Add these optional methods:

    // Count responses by user ID
    @Query("SELECT COUNT(r) FROM ResponseEntity r WHERE r.user.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);

    // Get recent responses with limit
    @Query("SELECT r FROM ResponseEntity r WHERE r.user.userId = :userId ORDER BY r.responseDate DESC")
    List<ResponseEntity> findRecentByUser(@Param("userId") Long userId, org.springframework.data.domain.Pageable pageable);

    // Search responses by content
    @Query("SELECT r FROM ResponseEntity r WHERE LOWER(r.responseValue) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<ResponseEntity> searchByContent(@Param("keyword") String keyword);

    // Get responses between dates
    @Query("SELECT r FROM ResponseEntity r WHERE r.user.userId = :userId AND r.responseDate BETWEEN :startDate AND :endDate")
    List<ResponseEntity> findByUserAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") java.time.LocalDateTime startDate,
            @Param("endDate") java.time.LocalDateTime endDate);


}
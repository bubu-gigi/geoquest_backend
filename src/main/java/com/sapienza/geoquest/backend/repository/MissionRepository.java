package com.sapienza.geoquest.backend.repository;

import com.sapienza.geoquest.backend.entity.MissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MissionRepository
        extends JpaRepository<MissionEntity, Long> {

    // =========================
    // USER MISSIONS
    // =========================

    List<MissionEntity> findByUserId(Long userId);

    List<MissionEntity> findByUserIdAndStatus(
            Long userId,
            String status
    );

    List<MissionEntity> findByUserIdAndDifficulty(
            Long userId,
            String difficulty
    );

    List<MissionEntity> findByUserIdAndType(
            Long userId,
            String type
    );

    List<MissionEntity> findByUserIdAndStatusAndDifficulty(
            Long userId,
            String status,
            String difficulty
    );

    List<MissionEntity> findByUserIdAndStatusAndType(
            Long userId,
            String status,
            String type
    );

    List<MissionEntity> findByUserIdAndDifficultyAndType(
            Long userId,
            String difficulty,
            String type
    );

    List<MissionEntity> findByUserIdAndStatusAndDifficultyAndType(
            Long userId,
            String status,
            String difficulty,
            String type
    );

    // =========================
    // LIMIT 20
    // =========================

    long countByUserIdAndStatusNot(
            Long userId,
            String status
    );
}
package com.sapienza.geoquest.backend.repository;

import com.sapienza.geoquest.backend.entity.PhotoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PhotoRepository
        extends JpaRepository<PhotoEntity, Long> {

    Optional<PhotoEntity> findByMissionId(
            Long missionId
    );

    boolean existsByMissionId(
            Long missionId
    );
}
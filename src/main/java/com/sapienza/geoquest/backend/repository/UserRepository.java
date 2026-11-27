package com.sapienza.geoquest.backend.repository;

import com.sapienza.geoquest.backend.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByFirebaseUid(String firebaseUid);

    Optional<UserEntity> findByUsername(String username);

    Optional<UserEntity> findByEmail(String email);

    boolean existsByFirebaseUid(String firebaseUid);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
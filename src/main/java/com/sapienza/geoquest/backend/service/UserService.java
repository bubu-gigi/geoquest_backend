package com.sapienza.geoquest.backend.service;

import com.sapienza.geoquest.backend.dto.user.UserCreateRequest;
import com.sapienza.geoquest.backend.dto.user.UserUpdateRequest;
import com.sapienza.geoquest.backend.entity.UserEntity;
import com.sapienza.geoquest.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<UserEntity> findAll() {
        return userRepository.findAll();
    }

    public UserEntity findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found: " + id)
                );
    }

    public UserEntity findByFirebaseUid(String firebaseUid) {
        return userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with Firebase UID: "
                                        + firebaseUid
                        )
                );
    }

    public UserEntity create(UserCreateRequest request) {

        OffsetDateTime now = OffsetDateTime.now();

        UserEntity user = UserEntity.builder()
                .firebaseUid(request.firebaseUid())
                .username(request.username())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .profileImageUrl(request.profileImageUrl())
                .experiencePoints(0)
                .completedMissions(0)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return userRepository.save(user);
    }

    public UserEntity update(
            Long id,
            UserUpdateRequest request
    ) {

        UserEntity user = findById(id);

        user.setUsername(request.username());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setProfileImageUrl(request.profileImageUrl());

        user.setUpdatedAt(
                OffsetDateTime.now()
        );

        return userRepository.save(user);
    }

    public void delete(Long id) {

        UserEntity user = findById(id);

        userRepository.delete(user);
    }
}
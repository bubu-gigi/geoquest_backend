package com.sapienza.geoquest.backend.mapper;

import com.sapienza.geoquest.backend.dto.user.UserResponse;
import com.sapienza.geoquest.backend.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(UserEntity user) {

        return new UserResponse(
                user.getId(),
                user.getFirebaseUid(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getProfileImageUrl(),
                user.getExperiencePoints(),
                user.getCompletedMissions(),
                user.getCreatedAt()
        );
    }
}
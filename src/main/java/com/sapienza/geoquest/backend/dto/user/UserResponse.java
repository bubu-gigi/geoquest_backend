package com.sapienza.geoquest.backend.dto.user;

import java.time.OffsetDateTime;

public record UserResponse(
        Long id,
        String firebaseUid,
        String username,
        String firstName,
        String lastName,
        String email,
        String profileImageUrl,
        Integer experiencePoints,
        Integer completedMissions,
        OffsetDateTime createdAt
) {
}

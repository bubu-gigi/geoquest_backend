package com.sapienza.geoquest.backend.dto.user;

public record UserCreateRequest(
        String firebaseUid,
        String username,
        String firstName,
        String lastName,
        String email,
        String profileImageUrl
) {
}
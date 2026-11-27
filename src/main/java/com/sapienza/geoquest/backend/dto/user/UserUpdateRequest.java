package com.sapienza.geoquest.backend.dto.user;

public record UserUpdateRequest(
        String username,
        String firstName,
        String lastName,
        String profileImageUrl
) {
}
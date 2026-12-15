package com.sapienza.geoquest.backend.mapper;

import com.sapienza.geoquest.backend.dto.user.UserResponse;
import com.sapienza.geoquest.backend.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
    }

    @Test
    void shouldMapUserEntityToResponse() {
        OffsetDateTime createdAt =
                OffsetDateTime.parse("2026-12-15T10:00:00Z");

        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setFirebaseUid("firebase-uid-123");
        user.setUsername("guglielmo");
        user.setFirstName("Guglielmo");
        user.setLastName("Rossi");
        user.setEmail("guglielmo@example.com");
        user.setProfileImageUrl("https://example.com/profile.jpg");
        user.setExperiencePoints(250);
        user.setCompletedMissions(12);
        user.setCreatedAt(createdAt);

        UserResponse response = userMapper.toResponse(user);

        assertEquals(1L, response.id());
        assertEquals("firebase-uid-123", response.firebaseUid());
        assertEquals("guglielmo", response.username());
        assertEquals("Guglielmo", response.firstName());
        assertEquals("Rossi", response.lastName());
        assertEquals("guglielmo@example.com", response.email());
        assertEquals("https://example.com/profile.jpg", response.profileImageUrl());
        assertEquals(250, response.experiencePoints());
        assertEquals(12, response.completedMissions());
        assertEquals(createdAt, response.createdAt());
    }

    @Test
    void shouldMapUserEntityWithNullOptionalFields() {
        UserEntity user = new UserEntity();
        user.setId(2L);
        user.setFirebaseUid("firebase-uid-456");
        user.setUsername("player2");

        UserResponse response = userMapper.toResponse(user);

        assertEquals(2L, response.id());
        assertEquals("firebase-uid-456", response.firebaseUid());
        assertEquals("player2", response.username());
        assertNull(response.firstName());
        assertNull(response.lastName());
        assertNull(response.email());
        assertNull(response.profileImageUrl());
        assertNull(response.experiencePoints());
        assertNull(response.completedMissions());
        assertNull(response.createdAt());
    }

    @Test
    void shouldMapAllUserStatistics() {
        UserEntity user = new UserEntity();
        user.setExperiencePoints(1500);
        user.setCompletedMissions(75);

        UserResponse response = userMapper.toResponse(user);

        assertEquals(1500, response.experiencePoints());
        assertEquals(75, response.completedMissions());
    }
}
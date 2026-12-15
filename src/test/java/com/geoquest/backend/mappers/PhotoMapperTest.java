package com.sapienza.geoquest.backend.mapper;

import com.sapienza.geoquest.backend.dto.photo.PhotoResponse;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.entity.PhotoEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PhotoMapperTest {

    private PhotoMapper photoMapper;

    @BeforeEach
    void setUp() {
        photoMapper = new PhotoMapper();
    }

    @Test
    void shouldMapPhotoEntityToResponse() {
        OffsetDateTime capturedAt =
                OffsetDateTime.parse("2026-12-14T15:30:00Z");

        OffsetDateTime createdAt =
                OffsetDateTime.parse("2026-12-14T15:35:00Z");

        MissionEntity mission = new MissionEntity();
        mission.setId(10L);

        PhotoEntity photo = PhotoEntity.builder()
                .id(1L)
                .mission(mission)
                .storageUrl("missions/10/photo.jpg")
                .capturedAt(capturedAt)
                .createdAt(createdAt)
                .build();

        PhotoResponse response = photoMapper.toResponse(photo);

        assertEquals(1L, response.id());
        assertEquals(10L, response.missionId());
        assertEquals("/api/photos/1/content", response.storageUrl());
        assertEquals(capturedAt, response.capturedAt());
        assertEquals(createdAt, response.createdAt());
    }

    @Test
    void shouldMapPhotoEntityWithNullDates() {
        MissionEntity mission = new MissionEntity();
        mission.setId(20L);

        PhotoEntity photo = PhotoEntity.builder()
                .id(2L)
                .mission(mission)
                .storageUrl("missions/20/photo.jpg")
                .build();

        PhotoResponse response = photoMapper.toResponse(photo);

        assertEquals(2L, response.id());
        assertEquals(20L, response.missionId());
        assertEquals("/api/photos/2/content", response.storageUrl());
        assertNull(response.capturedAt());
        assertNull(response.createdAt());
    }

    @Test
    void shouldUsePhotoIdInStorageUrl() {
        MissionEntity mission = new MissionEntity();
        mission.setId(30L);

        PhotoEntity photo = PhotoEntity.builder()
                .id(99L)
                .mission(mission)
                .build();

        PhotoResponse response = photoMapper.toResponse(photo);

        assertEquals("/api/photos/99/content", response.storageUrl());
    }
}
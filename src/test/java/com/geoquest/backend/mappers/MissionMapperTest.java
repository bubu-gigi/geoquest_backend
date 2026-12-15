package com.sapienza.geoquest.backend.mapper;

import com.sapienza.geoquest.backend.dto.mission.MissionRequest;
import com.sapienza.geoquest.backend.dto.mission.MissionResponse;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MissionMapperTest {

    private MissionMapper missionMapper;

    @BeforeEach
    void setUp() {
        missionMapper = new MissionMapper();
    }

    @Test
    void shouldMapMissionEntityToResponse() {
        OffsetDateTime createdAt =
                OffsetDateTime.parse("2026-12-15T10:00:00Z");

        MissionEntity mission = new MissionEntity();
        mission.setId(1L);
        mission.setTitle("Take a photo");
        mission.setDescription("Take a photo of a monument");
        mission.setType("PHOTO");
        mission.setDifficulty("EASY");
        mission.setReward(50);
        mission.setTargetLatitude(41.9028);
        mission.setTargetLongitude(12.4964);
        mission.setTargetOrientation(90.0);
        mission.setTargetValue(100);
        mission.setStatus("ACTIVE");
        mission.setAiVerified(true);
        mission.setAiConfidence(0.95f);
        mission.setAiExplanation("Photo successfully verified");
        mission.setCreatedAt(createdAt);

        MissionResponse response =
                missionMapper.toResponse(mission);

        assertEquals(1L, response.id());
        assertEquals("Take a photo", response.title());
        assertEquals("Take a photo of a monument", response.description());
        assertEquals("PHOTO", response.type());
        assertEquals("EASY", response.difficulty());
        assertEquals(50, response.reward());
        assertEquals(41.9028, response.targetLatitude());
        assertEquals(12.4964, response.targetLongitude());
        assertEquals(90.0, response.targetOrientation());
        assertEquals(100, response.targetValue());
        assertEquals("ACTIVE", response.status());
        assertEquals(true, response.aiVerified());
        assertEquals(0.95f, response.aiConfidence());
        assertEquals("Photo successfully verified", response.aiExplanation());
        assertEquals(createdAt, response.createdAt());
    }

    @Test
    void shouldMapMissionEntityWithNullOptionalFields() {
        MissionEntity mission = new MissionEntity();
        mission.setId(2L);
        mission.setTitle("Shake your phone");
        mission.setDescription("Shake your phone five times");
        mission.setType("SHAKE");
        mission.setDifficulty("MEDIUM");
        mission.setReward(30);
        mission.setStatus("ACTIVE");

        MissionResponse response =
                missionMapper.toResponse(mission);

        assertEquals(2L, response.id());
        assertEquals("Shake your phone", response.title());
        assertEquals("Shake your phone five times", response.description());
        assertEquals("SHAKE", response.type());
        assertEquals("MEDIUM", response.difficulty());
        assertEquals(30, response.reward());
        assertNull(response.targetLatitude());
        assertNull(response.targetLongitude());
        assertNull(response.targetOrientation());
        assertNull(response.targetValue());
        assertEquals("ACTIVE", response.status());
        assertNull(response.aiVerified());
        assertNull(response.aiConfidence());
        assertNull(response.aiExplanation());
        assertNull(response.createdAt());
    }

    @Test
    void shouldMapMissionRequestToEntity() {
        MissionRequest request = new MissionRequest(
                "Take a photo",
                "Take a photo of a monument",
                "PHOTO",
                "EASY",
                50,
                41.9028,
                12.4964,
                90.0,
                100,
                "ACTIVE"
        );

        MissionEntity mission =
                missionMapper.toEntity(request);

        assertEquals("Take a photo", mission.getTitle());
        assertEquals("Take a photo of a monument", mission.getDescription());
        assertEquals("PHOTO", mission.getType());
        assertEquals("EASY", mission.getDifficulty());
        assertEquals(50, mission.getReward());
        assertEquals(41.9028, mission.getTargetLatitude());
        assertEquals(12.4964, mission.getTargetLongitude());
        assertEquals(90.0, mission.getTargetOrientation());
        assertEquals(100, mission.getTargetValue());
        assertEquals("ACTIVE", mission.getStatus());
    }

    @Test
    void shouldMapMissionRequestWithNullOptionalFields() {
        MissionRequest request = new MissionRequest(
                "Shake your phone",
                "Shake your phone five times",
                "SHAKE",
                "MEDIUM",
                30,
                null,
                null,
                null,
                null,
                null
        );

        MissionEntity mission =
                missionMapper.toEntity(request);

        assertEquals("Shake your phone", mission.getTitle());
        assertEquals("Shake your phone five times", mission.getDescription());
        assertEquals("SHAKE", mission.getType());
        assertEquals("MEDIUM", mission.getDifficulty());
        assertEquals(30, mission.getReward());
        assertNull(mission.getTargetLatitude());
        assertNull(mission.getTargetLongitude());
        assertNull(mission.getTargetOrientation());
        assertNull(mission.getTargetValue());
        assertNull(mission.getStatus());
    }
}
package com.sapienza.geoquest.backend.dto.mission;

import java.time.OffsetDateTime;

public record MissionResponse(
        Long id,
        String title,
        String description,
        String type,
        String difficulty,
        Integer reward,
        Double targetLatitude,
        Double targetLongitude,
        Double targetOrientation,
        Integer targetValue,
        String status,
        Boolean aiVerified,
        Float aiConfidence,
        String aiExplanation,
        OffsetDateTime createdAt
) {}
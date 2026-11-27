package com.sapienza.geoquest.backend.dto.mission;

public record MissionRequest(
        String title,
        String description,
        String type,
        String difficulty,
        Integer reward,
        Double targetLatitude,
        Double targetLongitude,
        Double targetOrientation,
        Integer targetValue,
        String status
) {
}
package com.sapienza.geoquest.backend.dto.mission;

public record GenerateMissionsRequest(
        Long userId,
        int numberOfMissions,
        String difficulty,
        Double latitude,
        Double longitude
) {

    public boolean hasLocation() {
        return latitude != null && longitude != null;
    }
}

package com.sapienza.geoquest.backend.dto.photo;

import java.time.OffsetDateTime;

public record PhotoResponse(
        Long id,
        Long missionId,
        String storageUrl,
        OffsetDateTime capturedAt,
        OffsetDateTime createdAt
) {
}
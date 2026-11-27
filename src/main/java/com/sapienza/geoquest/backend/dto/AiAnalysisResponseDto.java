package com.sapienza.geoquest.backend.dto;

public record AiAnalysisResponseDto(
        boolean verified,
        double confidence,
        String explanation
) {
}
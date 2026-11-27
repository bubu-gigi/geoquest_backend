package com.sapienza.geoquest.backend.service.ai;

import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface AiService {

    String generateMissions(
            int numberOfMissions,
            String difficulty,
            Double latitude,
            Double longitude
    );

    AiAnalysisResponseDto analyzePhoto(
            MultipartFile photo,
            String missionDescription
    );

    String test();
}
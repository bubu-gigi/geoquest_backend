package com.sapienza.geoquest.backend.service.ai;

import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Primary
@RequiredArgsConstructor
@Slf4j
public class AiRouterService implements AiService {

    private final OpenAiService openAiService;
    private final GeminiService geminiService;

    @Override
    public String test() {

        try {
            log.info("AI primary: OpenAI");
            return openAiService.test();

        } catch (Exception e) {

            log.warn(
                    "OpenAI test failed, falling back to Gemini: {}",
                    e.getMessage()
            );

            return geminiService.test();
        }
    }

    @Override
    public String generateMissions(
            int numberOfMissions,
            String difficulty,
            Double latitude,
            Double longitude
    ) {

        try {

            log.info("AI mission generation: OpenAI");

            return openAiService.generateMissions(
                    numberOfMissions,
                    difficulty,
                    latitude,
                    longitude
            );

        } catch (Exception e) {

            log.warn(
                    "OpenAI mission generation failed, falling back to Gemini: {}",
                    e.getMessage()
            );

            return geminiService.generateMissions(
                    numberOfMissions,
                    difficulty,
                    latitude,
                    longitude
            );
        }
    }

    @Override
    public AiAnalysisResponseDto analyzePhoto(
            MultipartFile photo,
            String missionDescription
    ) {

        try {

            log.info("AI photo analysis: OpenAI");

            return openAiService.analyzePhoto(
                    photo,
                    missionDescription
            );

        } catch (Exception e) {

            log.warn(
                    "OpenAI photo analysis failed, falling back to Gemini: {}",
                    e.getMessage()
            );

            return geminiService.analyzePhoto(
                    photo,
                    missionDescription
            );
        }
    }
}
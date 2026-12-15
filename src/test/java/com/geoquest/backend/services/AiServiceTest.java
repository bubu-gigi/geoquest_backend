
package com.sapienza.geoquest.backend.service.ai;

import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private OpenAiService openAiService;

    @Mock
    private GeminiService geminiService;

    private AiRouterService router;

    private AiServiceHelper helper;

    @BeforeEach
    void setUp() {
        router = new AiRouterService(
                openAiService,
                geminiService
        );

        helper = new AiServiceHelper();
    }

    @Test
    void testShouldUseOpenAiWhenAvailable() {

        when(openAiService.test())
                .thenReturn("Hello GeoQuest!");

        String result = router.test();

        assertEquals("Hello GeoQuest!", result);

        verify(openAiService).test();
        verifyNoInteractions(geminiService);
    }

    @Test
    void testShouldFallbackToGeminiWhenOpenAiFails() {

        when(openAiService.test())
                .thenThrow(new RuntimeException("OpenAI unavailable"));

        when(geminiService.test())
                .thenReturn("Hello from Gemini!");

        String result = router.test();

        assertEquals("Hello from Gemini!", result);

        verify(openAiService).test();
        verify(geminiService).test();
    }

    @Test
    void generateMissionsShouldUseOpenAiWhenAvailable() {

        String expected = "[{\"title\":\"Mission 1\"}]";

        when(openAiService.generateMissions(
                3, "EASY", 41.9, 12.5
        )).thenReturn(expected);

        String result = router.generateMissions(
                3, "EASY", 41.9, 12.5
        );

        assertEquals(expected, result);

        verify(openAiService).generateMissions(
                3, "EASY", 41.9, 12.5
        );

        verifyNoInteractions(geminiService);
    }

    @Test
    void generateMissionsShouldFallbackToGeminiWhenOpenAiFails() {

        String expected = "[{\"title\":\"Gemini Mission\"}]";

        when(openAiService.generateMissions(
                3, "EASY", 41.9, 12.5
        )).thenThrow(new RuntimeException("OpenAI unavailable"));

        when(geminiService.generateMissions(
                3, "EASY", 41.9, 12.5
        )).thenReturn(expected);

        String result = router.generateMissions(
                3, "EASY", 41.9, 12.5
        );

        assertEquals(expected, result);

        verify(geminiService).generateMissions(
                3, "EASY", 41.9, 12.5
        );
    }

    @Test
    void analyzePhotoShouldUseOpenAiWhenAvailable() {

        MultipartFile photo = new MockMultipartFile(
                "photo",
                "test.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3}
        );

        String description = "Take a picture of a red car";

        AiAnalysisResponseDto expected =
                mock(AiAnalysisResponseDto.class);

        when(openAiService.analyzePhoto(photo, description))
                .thenReturn(expected);

        AiAnalysisResponseDto result =
                router.analyzePhoto(photo, description);

        assertSame(expected, result);

        verify(openAiService).analyzePhoto(photo, description);
        verifyNoInteractions(geminiService);
    }

    @Test
    void analyzePhotoShouldFallbackToGeminiWhenOpenAiFails() {

        MultipartFile photo = new MockMultipartFile(
                "photo",
                "test.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3}
        );

        String description = "Take a picture of a red car";

        AiAnalysisResponseDto expected =
                mock(AiAnalysisResponseDto.class);

        when(openAiService.analyzePhoto(photo, description))
                .thenThrow(new RuntimeException("OpenAI unavailable"));

        when(geminiService.analyzePhoto(photo, description))
                .thenReturn(expected);

        AiAnalysisResponseDto result =
                router.analyzePhoto(photo, description);

        assertSame(expected, result);

        verify(openAiService).analyzePhoto(photo, description);
        verify(geminiService).analyzePhoto(photo, description);
    }

    @Test
    void routerShouldPropagateExceptionWhenBothProvidersFail() {

        when(openAiService.test())
                .thenThrow(new RuntimeException("OpenAI unavailable"));

        when(geminiService.test())
                .thenThrow(new RuntimeException("Gemini unavailable"));

        assertThrows(
                RuntimeException.class,
                () -> router.test()
        );

        verify(openAiService).test();
        verify(geminiService).test();
    }

    @Test
    void shouldGenerateTestPrompt() {

        String prompt = helper.getPrompt(
                AiPromptType.TEST,
                0,
                null,
                null,
                null,
                null
        );

        assertEquals(
                "Say hello to GeoQuest in one short sentence.",
                prompt
        );
    }

    @Test
    void shouldGeneratePhotoAnalysisPrompt() {

        String description = "Take a picture of a red car";

        String prompt = helper.getPrompt(
                AiPromptType.PHOTO_ANALYSIS,
                0,
                null,
                null,
                null,
                description
        );

        assertTrue(prompt.contains(description));
        assertTrue(prompt.contains("verified"));
        assertTrue(prompt.contains("confidence"));
        assertTrue(prompt.contains("Return ONLY valid JSON"));
    }

    @Test
    void shouldGenerateMissionPromptWithLocation() {

        String prompt = helper.getPrompt(
                AiPromptType.MISSION_GENERATION,
                5,
                "MEDIUM",
                41.9028,
                12.4964,
                null
        );

        assertTrue(prompt.contains("Generate exactly 5 missions"));
        assertTrue(prompt.contains("MEDIUM"));
        assertTrue(prompt.contains("41.902800"));
        assertTrue(prompt.contains("12.496400"));
        assertTrue(prompt.contains("LOCATION missions"));
    }

    @Test
    void shouldGenerateMissionPromptWithoutLocation() {

        String prompt = helper.getPrompt(
                AiPromptType.MISSION_GENERATION,
                3,
                "EASY",
                null,
                null,
                null
        );

        assertTrue(prompt.contains("Generate exactly 3 missions"));
        assertTrue(prompt.contains("EASY"));
        assertTrue(prompt.contains("USER LOCATION IS NOT AVAILABLE"));
        assertTrue(prompt.contains("You MUST NOT generate LOCATION missions"));
    }

    @Test
    void shouldParseValidPhotoAnalysis() {

        String response = """
                ```json
                {
                    "verified": true,
                    "confidence": 0.95,
                    "explanation": "A red car is clearly visible."
                }
                ```
                """;

        AiAnalysisResponseDto result =
                helper.parseAnalysis(response);

        assertNotNull(result);
    }

    @Test
    void shouldRejectInvalidPhotoAnalysisJson() {

        String response = "This is not valid JSON";

        assertThrows(
                IllegalStateException.class,
                () -> helper.parseAnalysis(response)
        );
    }

    @Test
    void shouldParseGeneratedMissions() {

        String response = """
                [
                    {
                        "title": "Find a pattern",
                        "description": "Take a picture of a repeating pattern.",
                        "type": "PHOTO",
                        "difficulty": "EASY",
                        "reward": 100,
                        "targetLatitude": null,
                        "targetLongitude": null,
                        "targetOrientation": null,
                        "targetValue": null,
                        "status": "ACTIVE"
                    }
                ]
                """;

        List<?> missions =
                helper.parseGeneratedMissions(response);

        assertNotNull(missions);
        assertEquals(1, missions.size());
    }

    @Test
    void shouldParseEmptyMissionList() {

        List<?> missions =
                helper.parseGeneratedMissions("[]");

        assertNotNull(missions);
        assertTrue(missions.isEmpty());
    }

    @Test
    void shouldRejectInvalidMissionJson() {

        String response = "Invalid mission response";

        assertThrows(
                IllegalStateException.class,
                () -> helper.parseGeneratedMissions(response)
        );
    }
}

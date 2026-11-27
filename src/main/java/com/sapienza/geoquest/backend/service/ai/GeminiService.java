package com.sapienza.geoquest.backend.service.ai;

import com.google.genai.Client;
import com.google.genai.gaos.models.interactions.CreateModelInteraction;
import com.google.genai.gaos.models.interactions.InteractionsInput;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;
import com.google.genai.types.Content;
import com.google.genai.types.HttpOptions;
import com.google.genai.types.Part;
import com.google.genai.types.GenerateContentResponse;
import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service("geminiService")
@Slf4j
public class GeminiService implements AiService {

    private static final String MODEL = "gemini-3.5-flash-lite";

    private final Client client;
    private final AiServiceHelper helper;

    public GeminiService(
            @Value("${gemini.api-key}") String apiKey,
            AiServiceHelper helper
    ) {
        this.helper = helper;

        this.client = Client.builder()
                .apiKey(apiKey)
                .httpOptions(
                        HttpOptions.builder()
                                .apiVersion("v1")
                                .build()
                )
                .build();
    }

    @Override
    public String test() {
        return testGemini();
    }

    private String testGemini() {

        String prompt =
                helper.getPrompt(
                        AiPromptType.TEST,
                        0,
                        null,
                        null,
                        null,
                        null
                );

        CreateModelInteraction request =
                CreateModelInteraction.builder()
                        .model(MODEL)
                        .input(
                                InteractionsInput.of(prompt)
                        )
                        .build();

        var interaction =
                client.interactions
                        .create(
                                CreateInteractionRequestBody.of(
                                        request
                                )
                        )
                        .interaction()
                        .get();

        return extractText(interaction);
    }

    @Override
    public String generateMissions(
            int numberOfMissions,
            String difficulty,
            Double latitude,
            Double longitude
    ) {

        String prompt =
                helper.getPrompt(
                        AiPromptType.MISSION_GENERATION,
                        numberOfMissions,
                        difficulty,
                        latitude,
                        longitude,
                        null
                );

        GenerateContentResponse response =
                client.models.generateContent(
                        MODEL,
                        prompt,
                        null
                );

        return extractGeneratedText(response);
    }

    @Override
    public AiAnalysisResponseDto analyzePhoto(
            MultipartFile photo,
            String missionDescription
    ) {

        try {

            if (photo == null || photo.isEmpty()) {
                throw new IllegalArgumentException(
                        "Photo is empty"
                );
            }

            String prompt =
                    helper.getPrompt(
                            AiPromptType.PHOTO_ANALYSIS,
                            0,
                            null,
                            null,
                            null,
                            missionDescription
                    );

            String mimeType =
                    photo.getContentType() != null
                            ? photo.getContentType()
                            : "image/jpeg";

            Part textPart =
                    Part.fromText(prompt);

            Part imagePart =
                    Part.fromBytes(
                            photo.getBytes(),
                            mimeType
                    );

            Content content =
                    Content.builder()
                            .role("user")
                            .parts(
                                    List.of(
                                            textPart,
                                            imagePart
                                    )
                            )
                            .build();

            GenerateContentResponse response =
                    client.models.generateContent(
                            MODEL,
                            content,
                            null
                    );

            return helper.parseAnalysis(
                    extractGeneratedText(response)
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Gemini photo analysis failed",
                    e
            );
        }
    }

    private String extractGeneratedText(
            GenerateContentResponse response
    ) {

        if (response == null) {
            throw new IllegalStateException(
                    "Gemini returned null response"
            );
        }

        String text =
                response.text();

        if (text == null || text.isBlank()) {
            throw new IllegalStateException(
                    "Gemini returned no text"
            );
        }

        return text;
    }

    private String extractText(
            Object interaction
    ) {

        try {

            var stepsMethod =
                    interaction
                            .getClass()
                            .getMethod("steps");

            Object steps =
                    stepsMethod.invoke(interaction);

            if (steps instanceof List<?> list) {

                for (Object step : list) {

                    var contentMethod =
                            step.getClass()
                                    .getMethod("content");

                    Object content =
                            contentMethod.invoke(step);

                    if (content == null) {
                        continue;
                    }

                    var partsMethod =
                            content.getClass()
                                    .getMethod("parts");

                    Object parts =
                            partsMethod.invoke(content);

                    if (!(parts instanceof List<?> partList)) {
                        continue;
                    }

                    for (Object part : partList) {

                        var textMethod =
                                part.getClass()
                                        .getMethod("text");

                        Object text =
                                textMethod.invoke(part);

                        if (text instanceof String value
                                && !value.isBlank()) {

                            return value;
                        }
                    }
                }
            }

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to extract Gemini interaction text",
                    e
            );
        }

        throw new IllegalStateException(
                "Gemini returned no text"
        );
    }
}
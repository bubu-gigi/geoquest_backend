package com.sapienza.geoquest.backend.service.ai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.ChatModel;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseInputImage;
import com.openai.models.responses.ResponseInputItem;
import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

@Service
@Slf4j
public class OpenAiService implements AiService {

    private static final String MODEL = "gpt-6-luna";

    private final OpenAIClient client;
    private final AiServiceHelper helper;

    public OpenAiService(
            AiServiceHelper helper
    ) {
        this.helper = helper;
        this.client =
                OpenAIOkHttpClient.builder()
                        .fromEnv()
                        .timeout(Duration.ofSeconds(60))
                        .build();
    }

    @Override
    public String test() {

        String prompt =
                helper.getPrompt(
                        AiPromptType.TEST,
                        0,
                        null,
                        null,
                        null,
                        null
                );

        ResponseCreateParams params =
                ResponseCreateParams.builder()
                        .model(ChatModel.of(MODEL))
                        .input(prompt)
                        .build();

        Response response =
                client.responses().create(params);

        return extractText(response);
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

        ResponseCreateParams params =
                ResponseCreateParams.builder()
                        .model(ChatModel.of(MODEL))
                        .input(prompt)
                        .build();

        Response response =
                client.responses().create(params);

        return extractText(response);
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

            String mimeType =
                    photo.getContentType() != null
                            ? photo.getContentType()
                            : "image/jpeg";

            byte[] photoBytes = photo.getBytes();

            log.info(
                    "Photo received: {} bytes, contentType={}",
                    photoBytes.length,
                    mimeType
            );

            String base64 =
                    Base64.getEncoder()
                            .encodeToString(photoBytes);

            String imageDataUrl =
                    "data:"
                            + mimeType
                            + ";base64,"
                            + base64;

            String prompt =
                    helper.getPrompt(
                            AiPromptType.PHOTO_ANALYSIS,
                            0,
                            null,
                            null,
                            null,
                            missionDescription
                    );

            ResponseInputItem inputItem =
                    ResponseInputItem.ofMessage(
                            ResponseInputItem.Message.builder()
                                    .role(
                                            ResponseInputItem.Message.Role.USER
                                    )
                                    .addInputTextContent(prompt)
                                    .addContent(
                                            ResponseInputImage.builder()
                                                    .detail(
                                                            ResponseInputImage.Detail.AUTO
                                                    )
                                                    .imageUrl(imageDataUrl)
                                                    .build()
                                    )
                                    .build()
                    );

            ResponseCreateParams params =
                    ResponseCreateParams.builder()
                            .model(ChatModel.of(MODEL))
                            .inputOfResponse(
                                    List.of(inputItem)
                            )
                            .build();

            log.info(
                    "Sending photo to OpenAI: mission='{}', imageSize={} bytes",
                    missionDescription,
                    photoBytes.length
            );

            long start = System.currentTimeMillis();

            Response response =
                    client.responses().create(params);

            long elapsed =
                    System.currentTimeMillis() - start;

            log.info(
                    "OpenAI response received in {} ms",
                    elapsed
            );

            String result = extractText(response);

            log.info(
                    "OpenAI analysis result: {}",
                    result
            );

            return helper.parseAnalysis(result);

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to read uploaded photo",
                    e
            );
        }
    }

    private String extractText(
            Response response
    ) {

        return response.output()
                .stream()
                .flatMap(item -> item.message().stream())
                .flatMap(message -> message.content().stream())
                .flatMap(content -> content.outputText().stream())
                .map(outputText -> outputText.text())
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "OpenAI returned no text"
                        )
                );
    }
}
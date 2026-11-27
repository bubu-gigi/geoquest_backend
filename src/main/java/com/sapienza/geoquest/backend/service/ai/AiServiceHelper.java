package com.sapienza.geoquest.backend.service.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import com.sapienza.geoquest.backend.dto.mission.MissionRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AiServiceHelper {

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    public String getPrompt(
            AiPromptType type,
            int numberOfMissions,
            String difficulty,
            Double latitude,
            Double longitude,
            String missionDescription
    ) {

        return switch (type) {

            case TEST ->
                    "Say hello to GeoQuest in one short sentence.";

            case PHOTO_ANALYSIS ->
                    getPhotoAnalysisPrompt(
                            missionDescription
                    );

            case MISSION_GENERATION ->
                    getMissionGenerationPrompt(
                            numberOfMissions,
                            difficulty,
                            latitude,
                            longitude
                    );
        };
    }

    private String getPhotoAnalysisPrompt(
            String missionDescription
    ) {

        return """
            You are the strict AI verifier for a mobile game
            called GeoQuest.

            Your ONLY task is to determine whether the provided
            image actually satisfies the mission described below.

            Mission:
            %s

            IMPORTANT VERIFICATION RULES:

            1. Carefully inspect the actual image.
            2. The mission must be satisfied by something that is
               clearly visible in the image.
            3. Do NOT assume that an object has a required property
               if that property is not clearly visible.
            4. Do NOT give the user the benefit of the doubt.
            5. If you are uncertain whether the mission is satisfied,
               return verified=false.
            6. A generic object that does not satisfy the requested
               property must be rejected.
            7. The object must visibly satisfy the exact requirement
               expressed by the mission.
            8. Do not infer hidden properties, colors, materials,
               actions or characteristics that cannot be seen.
            9. Confidence represents your confidence in whether the
               mission is actually satisfied.

            Return ONLY valid JSON.
            Do not use markdown.
            Do not add text outside the JSON.

            Required format:

            {
              "verified": false,
              "confidence": 0.98,
              "explanation": "The image does not clearly satisfy the requested requirement."
            }

            Rules:

            - verified must be true or false
            - confidence must be between 0 and 1
            - explanation must be short and specific
            - When the mission requirement is not clearly satisfied,
              verified MUST be false
            """.formatted(
                missionDescription
        );
    }

    private String getMissionGenerationPrompt(
            int numberOfMissions,
            String difficulty,
            Double latitude,
            Double longitude
    ) {

        boolean locationAvailable =
                latitude != null &&
                        longitude != null;

        String locationRules;

        if (locationAvailable) {

            locationRules = """
                    LOCATION IS AVAILABLE.

                    User's current coordinates:
                    latitude = %f
                    longitude = %f

                    You may generate all available mission types:

                    - PHOTO
                    - LOCATION
                    - ORIENTATION
                    - MOVEMENT
                    - SHAKE

                    LOCATION missions:
                    - Must have targetLatitude and targetLongitude.
                    - The target must represent a plausible nearby destination.
                    - Prefer different target locations between missions.
                    - Do not place targets extremely far away.
                    - targetLatitude and targetLongitude must be valid.
                    - targetOrientation must be null.
                    - targetValue must be null.

                    ORIENTATION missions:
                    - targetLatitude must be null.
                    - targetLongitude must be null.
                    - targetOrientation must be between 0 and 359.
                    - targetValue must be null.
                    - Avoid repeating the same targetOrientation.
                    - Prefer significantly different directions.
                    - Do not repeatedly generate only 0, 90, 180 or 270 degrees.
                    - Use varied angles such as 23, 47, 76, 113, 137,
                      164, 201, 228, 251, 286, 319, 341 degrees.
                    - The mission descriptions must also vary.
                    - Do not repeatedly use descriptions such as
                      "Point your phone north".
                    - Use varied natural formulations describing
                      different compass directions.

                    PHOTO missions:
                    - targetLatitude must be null.
                    - targetLongitude must be null.
                    - targetOrientation must be null.
                    - targetValue must be null.
                    - Each PHOTO mission must require a different
                      visible subject, property or visual condition.
                    - Avoid repeatedly asking for generic objects
                      such as "something green".
                    - Prefer varied concepts such as colors,
                      shapes, textures, objects, signs, patterns,
                      architecture and environmental elements.

                    MOVEMENT missions:
                    - Require the user to walk a certain number of steps.
                    - targetLatitude must be null.
                    - targetLongitude must be null.
                    - targetOrientation must be null.
                    - targetValue must be a positive integer representing
                      the required number of steps.
                    - Vary the required step count.
                    - Do not repeatedly use the same targetValue.

                    SHAKE missions:
                    - Require the user to shake the smartphone a certain
                      number of times.
                    - targetLatitude must be null.
                    - targetLongitude must be null.
                    - targetOrientation must be null.
                    - targetValue must be a positive integer representing
                      the required number of shakes.
                    - Vary the required number of shakes.
                    - Do not repeatedly use the same targetValue.
                    """.formatted(
                    latitude,
                    longitude
            );

        } else {

            locationRules = """
                    USER LOCATION IS NOT AVAILABLE.

                    The user did not provide their geographic position.

                    You may generate:

                    - PHOTO
                    - ORIENTATION
                    - MOVEMENT
                    - SHAKE

                    You MUST NOT generate LOCATION missions.

                    ORIENTATION missions:
                    - targetLatitude must be null.
                    - targetLongitude must be null.
                    - targetOrientation must be between 0 and 359.
                    - targetValue must be null.
                    - Avoid repeating the same targetOrientation.
                    - Prefer significantly different directions.
                    - Do not repeatedly generate only 0, 90, 180 or 270 degrees.
                    - Use varied angles such as 23, 47, 76, 113, 137,
                      164, 201, 228, 251, 286, 319, 341 degrees.
                    - The mission descriptions must vary.
                    - Do not repeatedly use the same sentence structure.

                    PHOTO missions:
                    - targetLatitude must be null.
                    - targetLongitude must be null.
                    - targetOrientation must be null.
                    - targetValue must be null.
                    - Each PHOTO mission must require a different
                      visible subject, property or visual condition.
                    - Avoid repeatedly asking for generic objects
                      such as "something green".
                    - Prefer varied concepts such as colors,
                      shapes, textures, objects, signs, patterns,
                      architecture and environmental elements.

                    MOVEMENT missions:
                    - Require the user to walk a certain number of steps.
                    - targetLatitude must be null.
                    - targetLongitude must be null.
                    - targetOrientation must be null.
                    - targetValue must be a positive integer representing
                      the required number of steps.
                    - Vary the required step count.
                    - Do not repeatedly use the same targetValue.

                    SHAKE missions:
                    - Require the user to shake the smartphone a certain
                      number of times.
                    - targetLatitude must be null.
                    - targetLongitude must be null.
                    - targetOrientation must be null.
                    - targetValue must be a positive integer representing
                      the required number of shakes.
                    - Vary the required number of shakes.
                    - Do not repeatedly use the same targetValue.
                    """;
        }

        return """
                You are an AI mission generator for a mobile
                scavenger hunt game called GeoQuest.

                Generate exactly %d missions.

                Difficulty:
                %s

                %s

                IMPORTANT VARIETY REQUIREMENTS:

                Every generation must produce missions that feel
                different from previous generations.

                Do NOT fall into repetitive templates.

                RANDOMNESS AND VARIETY ARE REQUIRED.

                1. Randomly distribute the available mission types.
                2. Do not generate the same mission type for every mission
                   unless there is only one valid type available.
                3. Prefer using multiple different mission types in the
                   same generation.
                4. Vary titles and descriptions substantially.
                5. Do not reuse the same sentence structure repeatedly.
                6. Do not repeatedly use the same objects, concepts,
                   directions or target values.
                7. Avoid predictable sequences.
                8. Do not always choose the easiest or most obvious
                   target.
                9. Use different numerical values when a mission supports
                   numerical targets.
                10. Two missions are considered duplicates even if their
                    wording differs but their actual objective is
                    substantially the same.
                11. Before returning the result, internally compare all
                    generated missions and replace missions that are too
                    similar.
                12. Prefer surprising but realistic mission objectives.

                ORIENTATION VARIETY:

                Orientation missions are especially important.

                Do NOT repeatedly generate:

                "Point your phone north."
                "Point your phone south."
                "Point your phone east."
                "Point your phone west."

                Instead, use the full 0-359 degree range.

                Examples of valid target orientations include:

                17
                43
                68
                91
                124
                147
                173
                196
                217
                239
                264
                281
                307
                328
                346

                These are examples only.

                Do not simply copy these values.

                Choose different values each time.

                Orientation mission descriptions should also vary naturally,
                for example:

                "Turn toward the direction marked by the target."
                "Rotate your phone until it faces approximately 124 degrees."
                "Find the correct heading shown by your compass."
                "Align your phone with the required direction."

                Do not repeatedly use the same wording.

                GENERAL RULES:

                - Generate exactly the requested number of missions.
                - Use realistic and simple missions.
                - Rewards must be between 50 and 200.
                - Status must always be ACTIVE.
                - Do not generate duplicate missions.
                - Difficulty must match the requested difficulty.
                - Never generate a mission type forbidden by
                  the location rules above.
                - All mission-specific fields must follow the rules
                  for their mission type.

                Mission types:

                PHOTO:
                A mission requiring the user to take a photo
                satisfying the description.

                LOCATION:
                A mission requiring the user to physically reach
                a specific geographic location.

                ORIENTATION:
                A mission requiring the user to rotate/orient
                their phone toward a specific compass direction.

                MOVEMENT:
                A mission requiring the user to walk a specific
                number of steps.

                SHAKE:
                A mission requiring the user to shake the
                smartphone a specific number of times.

                Return ONLY valid JSON.
                Do not use markdown.
                Do not add any text outside the JSON.

                Required format:

                [
                  {
                    "title": "Find an unusual pattern",
                    "description": "Take a picture of a clearly visible repeating pattern around you.",
                    "type": "PHOTO",
                    "difficulty": "EASY",
                    "reward": 100,
                    "targetLatitude": null,
                    "targetLongitude": null,
                    "targetOrientation": null,
                    "targetValue": null,
                    "status": "ACTIVE"
                  },
                  {
                    "title": "Find the hidden heading",
                    "description": "Rotate your phone until it faces approximately 137 degrees.",
                    "type": "ORIENTATION",
                    "difficulty": "EASY",
                    "reward": 120,
                    "targetLatitude": null,
                    "targetLongitude": null,
                    "targetOrientation": 137,
                    "targetValue": null,
                    "status": "ACTIVE"
                  }
                ]
                """.formatted(
                numberOfMissions,
                difficulty,
                locationRules
        );
    }

    public AiAnalysisResponseDto parseAnalysis(
            String response
    ) {

        try {

            String json = cleanJson(response);

            return objectMapper.readValue(
                    json,
                    AiAnalysisResponseDto.class
            );

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Invalid AI analysis response: "
                            + response,
                    e
            );
        }
    }

    public List<MissionRequest> parseGeneratedMissions(
            String response
    ) {

        try {

            String json = cleanJson(response);

            return objectMapper.readValue(
                    json,
                    objectMapper.getTypeFactory()
                            .constructCollectionType(
                                    List.class,
                                    MissionRequest.class
                            )
            );

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Invalid AI mission response: "
                            + response,
                    e
            );
        }
    }

    private String cleanJson(
            String response
    ) {

        String json = response.trim();

        if (json.startsWith("```json")) {
            json = json.substring(7);
        }

        if (json.startsWith("```")) {
            json = json.substring(3);
        }

        if (json.endsWith("```")) {
            json = json.substring(
                    0,
                    json.length() - 3
            );
        }

        return json.trim();
    }
}
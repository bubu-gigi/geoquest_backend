package com.sapienza.geoquest.backend.service;

import com.sapienza.geoquest.backend.dto.mission.MissionRequest;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.entity.UserEntity;
import com.sapienza.geoquest.backend.repository.MissionRepository;
import com.sapienza.geoquest.backend.repository.UserRepository;
import com.sapienza.geoquest.backend.service.ai.AiService;
import com.sapienza.geoquest.backend.service.ai.AiServiceHelper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MissionService {

    private final MissionRepository missionRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final AiService aiService;
    private final AiServiceHelper aiServiceHelper;

    public List<MissionEntity> search(
            Long userId,
            String status,
            String difficulty,
            String type
    ) {
        if (status != null && difficulty != null && type != null) {
            return missionRepository
                    .findByUserIdAndStatusAndDifficultyAndType(
                            userId,
                            status,
                            difficulty,
                            type
                    );
        }

        if (status != null && difficulty != null) {
            return missionRepository
                    .findByUserIdAndStatusAndDifficulty(
                            userId,
                            status,
                            difficulty
                    );
        }

        if (status != null && type != null) {
            return missionRepository
                    .findByUserIdAndStatusAndType(
                            userId,
                            status,
                            type
                    );
        }

        if (difficulty != null && type != null) {
            return missionRepository
                    .findByUserIdAndDifficultyAndType(
                            userId,
                            difficulty,
                            type
                    );
        }

        if (status != null) {
            return missionRepository
                    .findByUserIdAndStatus(
                            userId,
                            status
                    );
        }

        if (difficulty != null) {
            return missionRepository
                    .findByUserIdAndDifficulty(
                            userId,
                            difficulty
                    );
        }

        if (type != null) {
            return missionRepository
                    .findByUserIdAndType(
                            userId,
                            type
                    );
        }

        return missionRepository.findByUserId(userId);
    }

    public MissionEntity findById(Long id) {
        return missionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Mission not found: " + id
                        )
                );
    }

    public MissionEntity create(MissionEntity mission) {

        OffsetDateTime now = OffsetDateTime.now();

        mission.setCreatedAt(now);
        mission.setUpdatedAt(now);

        if (mission.getStatus() == null) {
            mission.setStatus("ACTIVE");
        }

        return missionRepository.save(mission);
    }

    public void delete(Long id) {
        MissionEntity mission = findById(id);
        missionRepository.delete(mission);
    }

    @Transactional
    public MissionEntity complete(Long id) {

        MissionEntity mission = findById(id);

        if ("COMPLETED".equals(mission.getStatus())) {
            return mission;
        }

        UserEntity user = mission.getUser();

        if (user == null) {
            throw new RuntimeException(
                    "Mission has no assigned user: " + id
            );
        }

        Integer reward = mission.getReward();

        if (reward == null) {
            reward = 0;
        }

        OffsetDateTime now = OffsetDateTime.now();

        mission.setStatus("COMPLETED");
        mission.setCompletedAt(now);
        mission.setUpdatedAt(now);

        Integer currentXp = user.getExperiencePoints();

        if (currentXp == null) {
            currentXp = 0;
        }

        user.setExperiencePoints(
                currentXp + reward
        );

        Integer completedMissions =
                user.getCompletedMissions();

        if (completedMissions == null) {
            completedMissions = 0;
        }

        user.setCompletedMissions(
                completedMissions + 1
        );

        userRepository.save(user);

        return missionRepository.save(mission);
    }

    @Transactional
    public MissionEntity saveAiResult(
            Long id,
            boolean verified,
            float confidence,
            String explanation
    ) {

        MissionEntity mission = findById(id);

        mission.setAiVerified(verified);
        mission.setAiConfidence(confidence);
        mission.setAiExplanation(explanation);
        mission.setUpdatedAt(
                OffsetDateTime.now()
        );

        return missionRepository.save(mission);
    }

    @Transactional
    public List<MissionEntity> generateForUser(
            Long userId,
            int requestedNumber,
            String difficulty,
            Double latitude,
            Double longitude
    ) {

        UserEntity user =
                userService.findById(userId);

        long currentMissions =
                missionRepository.countByUserIdAndStatusNot(
                        userId,
                        "COMPLETED"
                );

        long availableSlots =
                20 - currentMissions;

        if (availableSlots <= 0) {
            return List.of();
        }

        int numberToGenerate =
                (int) Math.min(
                        requestedNumber,
                        Math.min(5, availableSlots)
                );

        String aiResponse =
                aiService.generateMissions(
                        numberToGenerate,
                        difficulty,
                        latitude,
                        longitude
                );

        List<MissionRequest> generatedRequests =
                aiServiceHelper.parseGeneratedMissions(
                        aiResponse
                );

        if (generatedRequests.size() != numberToGenerate) {
            throw new IllegalStateException(
                    "AI generated "
                            + generatedRequests.size()
                            + " missions instead of "
                            + numberToGenerate
            );
        }

        OffsetDateTime now =
                OffsetDateTime.now();

        return generatedRequests.stream()
                .map(request -> {

                    MissionEntity mission =
                            new MissionEntity();

                    mission.setUser(user);

                    mission.setTitle(
                            request.title()
                    );

                    mission.setDescription(
                            request.description()
                    );

                    mission.setType(
                            request.type()
                    );

                    mission.setDifficulty(
                            request.difficulty()
                    );

                    mission.setReward(
                            request.reward()
                    );

                    mission.setTargetLatitude(
                            request.targetLatitude()
                    );

                    mission.setTargetLongitude(
                            request.targetLongitude()
                    );

                    mission.setTargetOrientation(
                            request.targetOrientation()
                    );

                    mission.setTargetValue(
                            request.targetValue()
                    );

                    mission.setStatus("ACTIVE");

                    mission.setCreatedAt(now);
                    mission.setUpdatedAt(now);

                    return mission;
                })
                .map(missionRepository::save)
                .toList();
    }
}
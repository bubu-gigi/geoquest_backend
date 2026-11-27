package com.sapienza.geoquest.backend.mapper;

import com.sapienza.geoquest.backend.dto.mission.MissionRequest;
import com.sapienza.geoquest.backend.dto.mission.MissionResponse;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import org.springframework.stereotype.Component;

@Component
public class MissionMapper {

    public MissionResponse toResponse(MissionEntity mission) {
        return new MissionResponse(
                mission.getId(),
                mission.getTitle(),
                mission.getDescription(),
                mission.getType(),
                mission.getDifficulty(),
                mission.getReward(),
                mission.getTargetLatitude(),
                mission.getTargetLongitude(),
                mission.getTargetOrientation(),
                mission.getTargetValue(),
                mission.getStatus(),
                mission.getAiVerified(),
                mission.getAiConfidence(),
                mission.getAiExplanation(),
                mission.getCreatedAt()
        );
    }

    public MissionEntity toEntity(MissionRequest request) {

        MissionEntity mission = new MissionEntity();
        mission.setTitle(request.title());
        mission.setDescription(request.description());
        mission.setType(request.type());
        mission.setDifficulty(request.difficulty());
        mission.setReward(request.reward());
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
        mission.setStatus(
                request.status()
        );
        return mission;
    }
}
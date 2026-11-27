package com.sapienza.geoquest.backend.controller;

import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import com.sapienza.geoquest.backend.dto.mission.GenerateMissionsRequest;
import com.sapienza.geoquest.backend.dto.mission.MissionResponse;
import com.sapienza.geoquest.backend.mapper.MissionMapper;
import com.sapienza.geoquest.backend.service.MissionService;
import com.sapienza.geoquest.backend.service.ai.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;
    private final MissionMapper missionMapper;
    private final MissionService missionService;

    @GetMapping("/test")
    public String test() {
        return aiService.test();
    }

    @PostMapping(
            value = "/analyze",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public AiAnalysisResponseDto analyze(
            @RequestPart("photo") MultipartFile photo,
            @RequestParam String missionDescription
    ) {
        return aiService.analyzePhoto(
                photo,
                missionDescription
        );
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public List<MissionResponse> generateMissions(
            @RequestBody GenerateMissionsRequest request
    ) {

        return missionService.generateForUser(
                        request.userId(),
                        request.numberOfMissions(),
                        request.difficulty(),
                        request.latitude(),
                        request.longitude()
                )
                .stream()
                .map(missionMapper::toResponse)
                .toList();
    }
}
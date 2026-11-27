package com.sapienza.geoquest.backend.controller;

import com.sapienza.geoquest.backend.dto.mission.MissionRequest;
import com.sapienza.geoquest.backend.dto.mission.MissionResponse;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.mapper.MissionMapper;
import com.sapienza.geoquest.backend.service.MissionService;
import com.sapienza.geoquest.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
@RequiredArgsConstructor
public class MissionController {

    private final MissionService missionService;
    private final MissionMapper missionMapper;
    private final UserService userService;

    @GetMapping("/search")
    public List<MissionResponse> search(
            @RequestParam Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String type
    ) {
        return missionService.search(
                        userId,
                        status,
                        difficulty,
                        type
                )
                .stream()
                .map(missionMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public MissionResponse findById(
            @PathVariable Long id
    ) {
        return missionMapper.toResponse(
                missionService.findById(id)
        );
    }

    @PostMapping("/{id}/complete")
    public MissionResponse complete(
            @PathVariable Long id
    ) {
        return missionMapper.toResponse(
                missionService.complete(id)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MissionResponse create(
            @RequestParam Long userId,
            @RequestBody MissionRequest request
    ) {
        MissionEntity mission = missionMapper.toEntity(request);

        mission.setUser(
                userService.findById(userId)
        );

        return missionMapper.toResponse(
                missionService.create(mission)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long id
    ) {

        missionService.delete(id);
    }
}
package com.sapienza.geoquest.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sapienza.geoquest.backend.dto.mission.MissionRequest;
import com.sapienza.geoquest.backend.dto.mission.MissionResponse;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.entity.UserEntity;
import com.sapienza.geoquest.backend.mapper.MissionMapper;
import com.sapienza.geoquest.backend.service.MissionService;
import com.sapienza.geoquest.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MissionController.class)
class MissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MissionService missionService;

    @MockitoBean
    private MissionMapper missionMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldSearchMissions() throws Exception {
        MissionEntity mission = mock(MissionEntity.class);
        MissionResponse response = mock(MissionResponse.class);

        when(missionService.search(1L, "ACTIVE", "EASY", "PHOTO"))
                .thenReturn(List.of(mission));
        when(missionMapper.toResponse(mission)).thenReturn(response);

        mockMvc.perform(get("/api/missions/search")
                        .param("userId", "1")
                        .param("status", "ACTIVE")
                        .param("difficulty", "EASY")
                        .param("type", "PHOTO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(missionService).search(1L, "ACTIVE", "EASY", "PHOTO");
        verify(missionMapper).toResponse(mission);
    }

    @Test
    void shouldSearchMissionsWithoutOptionalFilters() throws Exception {
        when(missionService.search(1L, null, null, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/missions/search")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(missionService).search(1L, null, null, null);
    }

    @Test
    void shouldReturnBadRequestWhenUserIdIsMissing() throws Exception {
        mockMvc.perform(get("/api/missions/search"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(missionService);
    }

    @Test
    void shouldFindMissionById() throws Exception {
        MissionEntity mission = mock(MissionEntity.class);
        MissionResponse response = mock(MissionResponse.class);

        when(missionService.findById(10L)).thenReturn(mission);
        when(missionMapper.toResponse(mission)).thenReturn(response);

        mockMvc.perform(get("/api/missions/10"))
                .andExpect(status().isOk());

        verify(missionService).findById(10L);
        verify(missionMapper).toResponse(mission);
    }

    @Test
    void shouldCompleteMission() throws Exception {
        MissionEntity mission = mock(MissionEntity.class);
        MissionResponse response = mock(MissionResponse.class);

        when(missionService.complete(10L)).thenReturn(mission);
        when(missionMapper.toResponse(mission)).thenReturn(response);

        mockMvc.perform(post("/api/missions/10/complete"))
                .andExpect(status().isOk());

        verify(missionService).complete(10L);
        verify(missionMapper).toResponse(mission);
    }

    @Test
    void shouldCreateMission() throws Exception {
        MissionRequest request = new MissionRequest(
                "Take a photo",
                "Take a photo of a monument",
                "PHOTO",
                "EASY",
                50,
                null,
                null,
                null,
                null,
                "ACTIVE"
        );

        UserEntity user = mock(UserEntity.class);
        MissionEntity mission = mock(MissionEntity.class);
        MissionEntity savedMission = mock(MissionEntity.class);
        MissionResponse response = mock(MissionResponse.class);

        when(missionMapper.toEntity(any(MissionRequest.class)))
                .thenReturn(mission);
        when(userService.findById(1L)).thenReturn(user);
        when(missionService.create(mission)).thenReturn(savedMission);
        when(missionMapper.toResponse(savedMission)).thenReturn(response);

        mockMvc.perform(post("/api/missions")
                        .param("userId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(missionMapper).toEntity(any(MissionRequest.class));
        verify(userService).findById(1L);
        verify(mission).setUser(user);
        verify(missionService).create(mission);
        verify(missionMapper).toResponse(savedMission);
    }

    @Test
    void shouldReturnBadRequestWhenCreatingMissionWithoutUserId() throws Exception {
        mockMvc.perform(post("/api/missions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(missionService);
    }

    @Test
    void shouldDeleteMission() throws Exception {
        mockMvc.perform(delete("/api/missions/10"))
                .andExpect(status().isNoContent());

        verify(missionService).delete(10L);
        verifyNoInteractions(missionMapper, userService);
    }
}
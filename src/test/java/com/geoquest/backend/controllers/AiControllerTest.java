package com.sapienza.geoquest.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import com.sapienza.geoquest.backend.dto.mission.GenerateMissionsRequest;
import com.sapienza.geoquest.backend.dto.mission.MissionResponse;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.mapper.MissionMapper;
import com.sapienza.geoquest.backend.service.MissionService;
import com.sapienza.geoquest.backend.service.ai.AiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AiService aiService;

    @MockitoBean
    private MissionMapper missionMapper;

    @MockitoBean
    private MissionService missionService;

    @Test
    void shouldReturnAiServiceTestResult() throws Exception {
        when(aiService.test()).thenReturn("AI service working");

        mockMvc.perform(get("/api/ai/test"))
                .andExpect(status().isOk())
                .andExpect(content().string("AI service working"));

        verify(aiService).test();
    }

    @Test
    void shouldAnalyzePhoto() throws Exception {
        MockMultipartFile photo = new MockMultipartFile(
                "photo",
                "photo.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[]{1, 2, 3}
        );

        AiAnalysisResponseDto response = mock(
                AiAnalysisResponseDto.class
        );

        when(aiService.analyzePhoto(
                any(),
                eq("Take a picture of a dog")
        )).thenReturn(response);

        mockMvc.perform(multipart("/api/ai/analyze")
                        .file(photo)
                        .param(
                                "missionDescription",
                                "Take a picture of a dog"
                        ))
                .andExpect(status().isOk());

        verify(aiService).analyzePhoto(
                any(),
                eq("Take a picture of a dog")
        );
    }

    @Test
    void shouldGenerateMissions() throws Exception {
        GenerateMissionsRequest request = new GenerateMissionsRequest(
                1L,
                3,
                "EASY",
                41.9028,
                12.4964
        );

        MissionEntity mission = mock(MissionEntity.class);
        MissionResponse response = mock(MissionResponse.class);

        when(missionService.generateForUser(
                eq(1L),
                eq(3),
                eq("EASY"),
                eq(41.9028),
                eq(12.4964)
        )).thenReturn(List.of(mission));

        when(missionMapper.toResponse(mission))
                .thenReturn(response);

        mockMvc.perform(post("/api/ai/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(1));

        verify(missionService).generateForUser(
                1L,
                3,
                "EASY",
                41.9028,
                12.4964
        );

        verify(missionMapper).toResponse(mission);
    }

    @Test
    void shouldReturnEmptyListWhenNoMissionsAreGenerated() throws Exception {
        GenerateMissionsRequest request = new GenerateMissionsRequest(
                1L,
                3,
                "EASY",
                41.9028,
                12.4964
        );

        when(missionService.generateForUser(
                any(),
                any(),
                anyString(),
                any(),
                any()
        )).thenReturn(List.of());

        mockMvc.perform(post("/api/ai/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldReturnBadRequestWhenGenerateRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/ai/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
package com.sapienza.geoquest.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sapienza.geoquest.backend.dto.photo.PhotoResponse;
import com.sapienza.geoquest.backend.entity.PhotoEntity;
import com.sapienza.geoquest.backend.mapper.PhotoMapper;
import com.sapienza.geoquest.backend.service.PhotoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PhotoController.class)
class PhotoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PhotoService photoService;

    @MockitoBean
    private PhotoMapper photoMapper;

    @Test
    void shouldFindAllPhotos() throws Exception {
        PhotoEntity photo = mock(PhotoEntity.class);
        PhotoResponse response = mock(PhotoResponse.class);

        when(photoService.findAll()).thenReturn(List.of(photo));
        when(photoMapper.toResponse(photo)).thenReturn(response);

        mockMvc.perform(get("/api/photos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(photoService).findAll();
        verify(photoMapper).toResponse(photo);
    }

    @Test
    void shouldReturnEmptyListWhenNoPhotosExist() throws Exception {
        when(photoService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/photos"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(photoService).findAll();
        verifyNoInteractions(photoMapper);
    }

    @Test
    void shouldFindPhotoById() throws Exception {
        PhotoEntity photo = mock(PhotoEntity.class);
        PhotoResponse response = mock(PhotoResponse.class);

        when(photoService.findById(1L)).thenReturn(photo);
        when(photoMapper.toResponse(photo)).thenReturn(response);

        mockMvc.perform(get("/api/photos/1"))
                .andExpect(status().isOk());

        verify(photoService).findById(1L);
        verify(photoMapper).toResponse(photo);
    }

    @Test
    void shouldReturnPhotoContent() throws Exception {
        byte[] content = new byte[]{1, 2, 3, 4};

        when(photoService.download(1L)).thenReturn(content);

        mockMvc.perform(get("/api/photos/1/content"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(content));

        verify(photoService).download(1L);
    }

    @Test
    void shouldCreatePhotoWithoutCaptureTimestamp() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "photo",
                "photo.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[]{1, 2, 3}
        );

        PhotoEntity photo = mock(PhotoEntity.class);
        PhotoResponse response = mock(PhotoResponse.class);

        when(photoService.create(
                eq(10L),
                any(),
                isNull()
        )).thenReturn(photo);

        when(photoMapper.toResponse(photo)).thenReturn(response);

        mockMvc.perform(multipart("/api/photos/mission/10")
                        .file(file))
                .andExpect(status().isCreated());

        verify(photoService).create(
                eq(10L),
                any(),
                isNull()
        );
        verify(photoMapper).toResponse(photo);
    }

    @Test
    void shouldCreatePhotoWithCaptureTimestamp() throws Exception {
        OffsetDateTime capturedAt =
                OffsetDateTime.parse("2026-12-15T10:00:00+01:00");

        MockMultipartFile file = new MockMultipartFile(
                "photo",
                "photo.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[]{1, 2, 3}
        );

        PhotoEntity photo = mock(PhotoEntity.class);
        PhotoResponse response = mock(PhotoResponse.class);

        when(photoService.create(
                eq(10L),
                any(),
                eq(capturedAt)
        )).thenReturn(photo);

        when(photoMapper.toResponse(photo)).thenReturn(response);

        mockMvc.perform(multipart("/api/photos/mission/10")
                        .file(file)
                        .param("capturedAt", capturedAt.toString()))
                .andExpect(status().isCreated());

        verify(photoService).create(
                eq(10L),
                any(),
                eq(capturedAt)
        );
        verify(photoMapper).toResponse(photo);
    }

    @Test
    void shouldReturnBadRequestWhenPhotoPartIsMissing() throws Exception {
        mockMvc.perform(multipart("/api/photos/mission/10"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(photoService, photoMapper);
    }

    @Test
    void shouldDeletePhoto() throws Exception {
        mockMvc.perform(delete("/api/photos/1"))
                .andExpect(status().isNoContent());

        verify(photoService).delete(1L);
        verifyNoInteractions(photoMapper);
    }
}
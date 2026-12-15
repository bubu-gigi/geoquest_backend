package com.sapienza.geoquest.backend.service;

import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.entity.PhotoEntity;
import com.sapienza.geoquest.backend.repository.PhotoRepository;
import com.sapienza.geoquest.backend.service.ai.AiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoServiceTest {

    @Mock
    private PhotoRepository photoRepository;

    @Mock
    private MissionService missionService;

    @Mock
    private AiService aiService;

    @Mock
    private StorageService storageService;

    @InjectMocks
    private PhotoService photoService;

    private MissionEntity mission;
    private MultipartFile photo;

    @BeforeEach
    void setUp() {
        mission = new MissionEntity();
        mission.setId(1L);
        mission.setDescription("Take a photo of a monument");
        mission.setStatus("ACTIVE");

        photo = new MockMultipartFile(
                "photo",
                "monument.jpg",
                "image/jpeg",
                "test-image-content".getBytes()
        );
    }

    @Test
    void shouldFindAllPhotos() {
        List<PhotoEntity> photos = List.of(
                PhotoEntity.builder().storageUrl("photo-1.jpg").build(),
                PhotoEntity.builder().storageUrl("photo-2.jpg").build()
        );

        when(photoRepository.findAll()).thenReturn(photos);

        List<PhotoEntity> result = photoService.findAll();

        assertEquals(2, result.size());
        assertEquals(photos, result);
        verify(photoRepository).findAll();
    }

    @Test
    void shouldFindPhotoById() {
        PhotoEntity photoEntity = PhotoEntity.builder()
                .storageUrl("missions/1/photo.jpg")
                .build();

        when(photoRepository.findById(1L))
                .thenReturn(Optional.of(photoEntity));

        PhotoEntity result = photoService.findById(1L);

        assertEquals(photoEntity, result);
    }

    @Test
    void shouldThrowWhenPhotoDoesNotExist() {
        when(photoRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> photoService.findById(99L)
        );

        assertEquals("Photo not found: 99", exception.getMessage());
    }

    @Test
    void shouldRejectNullPhoto() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> photoService.create(1L, null, null)
        );

        assertEquals("Photo is empty", exception.getMessage());
        verifyNoInteractions(storageService, aiService, photoRepository);
    }

    @Test
    void shouldRejectEmptyPhoto() {
        MultipartFile emptyPhoto = new MockMultipartFile(
                "photo",
                "empty.jpg",
                "image/jpeg",
                new byte[0]
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> photoService.create(1L, emptyPhoto, null)
        );

        assertEquals("Photo is empty", exception.getMessage());
        verifyNoInteractions(storageService, aiService, photoRepository);
    }

    @Test
    void shouldCreatePhotoAndVerifyMission() throws IOException {
        AiAnalysisResponseDto analysis = mock(AiAnalysisResponseDto.class);

        when(missionService.findById(1L)).thenReturn(mission);
        when(photoRepository.findByMissionId(1L))
                .thenReturn(Optional.empty());
        when(photoRepository.save(any(PhotoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(aiService.analyzePhoto(photo, mission.getDescription()))
                .thenReturn(analysis);
        when(analysis.verified()).thenReturn(true);
        when(analysis.confidence()).thenReturn(0.98);
        when(analysis.explanation()).thenReturn("Photo verified");

        PhotoEntity result = photoService.create(1L, photo, null);

        assertNotNull(result);
        assertEquals(mission, result.getMission());
        assertTrue(result.getStorageUrl().startsWith("missions/1/"));
        assertTrue(result.getStorageUrl().endsWith(".jpg"));
        assertNotNull(result.getCapturedAt());
        assertNotNull(result.getCreatedAt());

        verify(storageService).upload(eq(photo), anyString());
        verify(photoRepository).save(any(PhotoEntity.class));
        verify(aiService).analyzePhoto(photo, mission.getDescription());
        verify(missionService).saveAiResult(
                1L, true, 0.98f, "Photo verified"
        );
        verify(missionService).complete(1L);
    }

    @Test
    void shouldCreatePhotoWithoutCompletingMissionWhenNotVerified() throws IOException {
        AiAnalysisResponseDto analysis = mock(AiAnalysisResponseDto.class);

        when(missionService.findById(1L)).thenReturn(mission);
        when(photoRepository.findByMissionId(1L))
                .thenReturn(Optional.empty());
        when(photoRepository.save(any(PhotoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(aiService.analyzePhoto(photo, mission.getDescription()))
                .thenReturn(analysis);
        when(analysis.verified()).thenReturn(false);
        when(analysis.confidence()).thenReturn(0.45);
        when(analysis.explanation()).thenReturn("Photo does not match");

        PhotoEntity result = photoService.create(1L, photo, null);

        assertNotNull(result);

        verify(missionService).saveAiResult(
                1L, false, 0.45f, "Photo does not match"
        );
        verify(missionService, never()).complete(1L);
    }

    @Test
    void shouldUseProvidedCaptureDate() throws IOException {
        AiAnalysisResponseDto analysis = mock(AiAnalysisResponseDto.class);
        OffsetDateTime capturedAt = OffsetDateTime.parse("2026-12-10T12:30:00Z");

        when(missionService.findById(1L)).thenReturn(mission);
        when(photoRepository.findByMissionId(1L))
                .thenReturn(Optional.empty());
        when(photoRepository.save(any(PhotoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(aiService.analyzePhoto(photo, mission.getDescription()))
                .thenReturn(analysis);
        when(analysis.verified()).thenReturn(false);
        when(analysis.confidence()).thenReturn(0.5);
        when(analysis.explanation()).thenReturn("Not verified");

        PhotoEntity result = photoService.create(1L, photo, capturedAt);

        assertEquals(capturedAt, result.getCapturedAt());
    }

    @Test
    void shouldReplaceExistingPhoto() throws IOException {
        AiAnalysisResponseDto analysis = mock(AiAnalysisResponseDto.class);

        PhotoEntity existingPhoto = PhotoEntity.builder()
                .mission(mission)
                .storageUrl("missions/1/old-photo.jpg")
                .capturedAt(OffsetDateTime.now().minusDays(1))
                .createdAt(OffsetDateTime.now().minusDays(1))
                .build();

        when(missionService.findById(1L)).thenReturn(mission);
        when(photoRepository.findByMissionId(1L))
                .thenReturn(Optional.of(existingPhoto));
        when(photoRepository.save(any(PhotoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(aiService.analyzePhoto(photo, mission.getDescription()))
                .thenReturn(analysis);
        when(analysis.verified()).thenReturn(false);
        when(analysis.confidence()).thenReturn(0.5);
        when(analysis.explanation()).thenReturn("Not verified");

        PhotoEntity result = photoService.create(1L, photo, null);

        assertSame(existingPhoto, result);
        assertTrue(result.getStorageUrl().startsWith("missions/1/"));
        assertNotEquals("missions/1/old-photo.jpg", result.getStorageUrl());

        verify(storageService).delete("missions/1/old-photo.jpg");
    }

    @Test
    void shouldContinueWhenOldPhotoDeletionFails() throws IOException {
        AiAnalysisResponseDto analysis = mock(AiAnalysisResponseDto.class);

        PhotoEntity existingPhoto = PhotoEntity.builder()
                .mission(mission)
                .storageUrl("missions/1/old-photo.jpg")
                .build();

        when(missionService.findById(1L)).thenReturn(mission);
        when(photoRepository.findByMissionId(1L))
                .thenReturn(Optional.of(existingPhoto));
        when(photoRepository.save(any(PhotoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(aiService.analyzePhoto(photo, mission.getDescription()))
                .thenReturn(analysis);
        when(analysis.verified()).thenReturn(false);
        when(analysis.confidence()).thenReturn(0.5);
        when(analysis.explanation()).thenReturn("Not verified");

        doThrow(new RuntimeException("Storage unavailable"))
                .when(storageService).delete("missions/1/old-photo.jpg");

        PhotoEntity result = photoService.create(1L, photo, null);

        assertNotNull(result);
        verify(photoRepository).save(existingPhoto);
    }

    @Test
    void shouldWrapUploadIOException() throws IOException {
        when(missionService.findById(1L)).thenReturn(mission);

        doThrow(new IOException("Upload failed"))
                .when(storageService).upload(eq(photo), anyString());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> photoService.create(1L, photo, null)
        );

        assertEquals(
                "Failed to upload photo to Cloud Storage",
                exception.getMessage()
        );
        assertInstanceOf(IOException.class, exception.getCause());

        verify(photoRepository, never()).save(any());
        verifyNoInteractions(aiService);
    }

    @Test
    void shouldDownloadPhoto() {
        PhotoEntity photoEntity = PhotoEntity.builder()
                .storageUrl("missions/1/photo.jpg")
                .build();

        byte[] expectedContent = "image-content".getBytes();

        when(photoRepository.findById(1L))
                .thenReturn(Optional.of(photoEntity));
        when(storageService.download("missions/1/photo.jpg"))
                .thenReturn(expectedContent);

        byte[] result = photoService.download(1L);

        assertArrayEquals(expectedContent, result);
        verify(storageService).download("missions/1/photo.jpg");
    }

    @Test
    void shouldDeletePhotoFromStorageAndRepository() {
        PhotoEntity photoEntity = PhotoEntity.builder()
                .storageUrl("missions/1/photo.jpg")
                .build();

        when(photoRepository.findById(1L))
                .thenReturn(Optional.of(photoEntity));

        photoService.delete(1L);

        verify(storageService).delete("missions/1/photo.jpg");
        verify(photoRepository).delete(photoEntity);
    }

    @Test
    void shouldReturnDefaultExtensionWhenFilenameIsNull() throws IOException {
        MultipartFile photoWithoutFilename = new MockMultipartFile(
                "photo",
                null,
                "image/jpeg",
                "image-content".getBytes()
        );

        AiAnalysisResponseDto analysis = mock(AiAnalysisResponseDto.class);

        when(missionService.findById(1L)).thenReturn(mission);
        when(photoRepository.findByMissionId(1L))
                .thenReturn(Optional.empty());
        when(photoRepository.save(any(PhotoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(aiService.analyzePhoto(photoWithoutFilename, mission.getDescription()))
                .thenReturn(analysis);
        when(analysis.verified()).thenReturn(false);
        when(analysis.confidence()).thenReturn(0.5);
        when(analysis.explanation()).thenReturn("Not verified");

        PhotoEntity result = photoService.create(
                1L, photoWithoutFilename, null
        );

        assertTrue(result.getStorageUrl().endsWith(".jpg"));
    }

    @Test
    void shouldPreserveOriginalFileExtension() throws IOException {
        MultipartFile pngPhoto = new MockMultipartFile(
                "photo",
                "monument.png",
                "image/png",
                "image-content".getBytes()
        );

        AiAnalysisResponseDto analysis = mock(AiAnalysisResponseDto.class);

        when(missionService.findById(1L)).thenReturn(mission);
        when(photoRepository.findByMissionId(1L))
                .thenReturn(Optional.empty());
        when(photoRepository.save(any(PhotoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(aiService.analyzePhoto(pngPhoto, mission.getDescription()))
                .thenReturn(analysis);
        when(analysis.verified()).thenReturn(false);
        when(analysis.confidence()).thenReturn(0.5);
        when(analysis.explanation()).thenReturn("Not verified");

        PhotoEntity result = photoService.create(1L, pngPhoto, null);

        assertTrue(result.getStorageUrl().endsWith(".png"));
    }
}
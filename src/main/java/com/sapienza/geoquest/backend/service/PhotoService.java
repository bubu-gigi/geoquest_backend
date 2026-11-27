package com.sapienza.geoquest.backend.service;

import com.sapienza.geoquest.backend.dto.AiAnalysisResponseDto;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.entity.PhotoEntity;
import com.sapienza.geoquest.backend.repository.PhotoRepository;
import com.sapienza.geoquest.backend.service.ai.AiService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoService {

    private final PhotoRepository photoRepository;
    private final MissionService missionService;
    private final AiService aiService;
    private final StorageService storageService;

    public List<PhotoEntity> findAll() {
        return photoRepository.findAll();
    }

    public PhotoEntity findById(Long id) {
        return photoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Photo not found: " + id
                        )
                );
    }

    @Transactional
    public PhotoEntity create(
            Long missionId,
            MultipartFile photo,
            OffsetDateTime capturedAt
    ) {

        if (photo == null || photo.isEmpty()) {
            throw new IllegalArgumentException(
                    "Photo is empty"
            );
        }

        MissionEntity mission =
                missionService.findById(missionId);

        String extension =
                getExtension(
                        photo.getOriginalFilename()
                );

        String objectName =
                "missions/"
                        + missionId
                        + "/"
                        + UUID.randomUUID()
                        + extension;

        try {
            storageService.upload(
                    photo,
                    objectName
            );

            OffsetDateTime now =
                    OffsetDateTime.now();

            Optional<PhotoEntity> existingPhoto =
                    photoRepository.findByMissionId(
                            missionId
                    );

            PhotoEntity entity;

            String oldStorageUrl = null;

            if (existingPhoto.isPresent()) {

                entity = existingPhoto.get();

                oldStorageUrl =
                        entity.getStorageUrl();

                entity.setStorageUrl(
                        objectName
                );

                entity.setCapturedAt(
                        capturedAt != null
                                ? capturedAt
                                : now
                );

                entity.setCreatedAt(now);

            } else {

                entity =
                        PhotoEntity.builder()
                                .mission(mission)
                                .storageUrl(objectName)
                                .capturedAt(
                                        capturedAt != null
                                                ? capturedAt
                                                : now
                                )
                                .createdAt(now)
                                .build();
            }

            PhotoEntity savedPhoto =
                    photoRepository.save(entity);

            String missionDescription =
                    mission.getDescription();

            AiAnalysisResponseDto analysis =
                    aiService.analyzePhoto(
                            photo,
                            missionDescription
                    );

            log.info(
                    "AI PHOTO ANALYSIS - missionId={}, verified={}, confidence={}, explanation={}",
                    missionId,
                    analysis.verified(),
                    analysis.confidence(),
                    analysis.explanation()
            );

            missionService.saveAiResult(
                    missionId,
                    analysis.verified(),
                    (float) analysis.confidence(),
                    analysis.explanation()
            );


            if (analysis.verified()) {

                missionService.complete(
                        missionId
                );
            }

            if (oldStorageUrl != null) {

                try {

                    storageService.delete(
                            oldStorageUrl
                    );

                } catch (Exception e) {

                    log.warn(
                            "Could not delete old photo from storage: {}",
                            oldStorageUrl,
                            e
                    );
                }
            }

            return savedPhoto;

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to upload photo to Cloud Storage",
                    e
            );
        }
    }

    public byte[] download(Long id) {

        PhotoEntity photo =
                findById(id);

        return storageService.download(
                photo.getStorageUrl()
        );
    }

    public void delete(Long id) {

        PhotoEntity photo =
                findById(id);

        storageService.delete(
                photo.getStorageUrl()
        );

        photoRepository.delete(photo);
    }

    private String getExtension(
            String filename
    ) {

        if (
                filename == null ||
                        !filename.contains(".")
        ) {
            return ".jpg";
        }

        return filename.substring(
                filename.lastIndexOf(".")
        );
    }
}
package com.sapienza.geoquest.backend.repository;

import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.entity.PhotoEntity;
import com.sapienza.geoquest.backend.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PhotoRepositoryTest {

    @Autowired
    private PhotoRepository photoRepository;

    @Autowired
    private MissionRepository missionRepository;

    @Autowired
    private UserRepository userRepository;

    private MissionEntity mission;
    private MissionEntity secondMission;

    @BeforeEach
    void setUp() {
        photoRepository.deleteAll();
        missionRepository.deleteAll();
        userRepository.deleteAll();

        UserEntity user = new UserEntity();
        user.setFirebaseUid("firebase-photo-test");
        user.setUsername("photouser");
        user.setExperiencePoints(0);
        user.setCompletedMissions(0);
        user = userRepository.save(user);

        mission = createMission("Take a photo", user);
        secondMission = createMission("Photograph a monument", user);

        mission = missionRepository.save(mission);
        secondMission = missionRepository.save(secondMission);
    }

    private MissionEntity createMission(
            String title,
            UserEntity user
    ) {
        MissionEntity mission = new MissionEntity();
        mission.setTitle(title);
        mission.setDescription(title);
        mission.setType("PHOTO");
        mission.setDifficulty("EASY");
        mission.setStatus("ACTIVE");
        mission.setReward(50);
        mission.setUser(user);
        return mission;
    }

    private PhotoEntity createPhoto(
            MissionEntity mission,
            String storageUrl
    ) {
        return PhotoEntity.builder()
                .mission(mission)
                .storageUrl(storageUrl)
                .capturedAt(OffsetDateTime.now())
                .createdAt(OffsetDateTime.now())
                .build();
    }

    @Test
    void shouldFindPhotoByMissionId() {
        PhotoEntity photo = createPhoto(
                mission,
                "missions/1/photo.jpg"
        );

        photoRepository.save(photo);

        Optional<PhotoEntity> result =
                photoRepository.findByMissionId(mission.getId());

        assertTrue(result.isPresent());
        assertEquals(
                "missions/1/photo.jpg",
                result.get().getStorageUrl()
        );
        assertEquals(
                mission.getId(),
                result.get().getMission().getId()
        );
    }

    @Test
    void shouldReturnEmptyWhenMissionHasNoPhoto() {
        Optional<PhotoEntity> result =
                photoRepository.findByMissionId(mission.getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldCheckIfPhotoExistsForMission() {
        photoRepository.save(
                createPhoto(mission, "missions/1/photo.jpg")
        );

        assertTrue(
                photoRepository.existsByMissionId(mission.getId())
        );
    }

    @Test
    void shouldReturnFalseWhenMissionHasNoPhoto() {
        assertFalse(
                photoRepository.existsByMissionId(mission.getId())
        );
    }

    @Test
    void shouldFindCorrectPhotoAmongDifferentMissions() {
        photoRepository.save(
                createPhoto(mission, "missions/1/photo.jpg")
        );

        photoRepository.save(
                createPhoto(secondMission, "missions/2/photo.jpg")
        );

        Optional<PhotoEntity> firstResult =
                photoRepository.findByMissionId(mission.getId());

        Optional<PhotoEntity> secondResult =
                photoRepository.findByMissionId(secondMission.getId());

        assertTrue(firstResult.isPresent());
        assertTrue(secondResult.isPresent());

        assertEquals(
                "missions/1/photo.jpg",
                firstResult.get().getStorageUrl()
        );

        assertEquals(
                "missions/2/photo.jpg",
                secondResult.get().getStorageUrl()
        );
    }

    @Test
    void shouldReturnFalseForUnknownMissionId() {
        assertFalse(photoRepository.existsByMissionId(999L));

        assertTrue(
                photoRepository.findByMissionId(999L).isEmpty()
        );
    }

    @Test
    void shouldDeletePhotoAndUpdateExistenceCheck() {
        PhotoEntity photo = photoRepository.save(
                createPhoto(mission, "missions/1/photo.jpg")
        );

        assertTrue(
                photoRepository.existsByMissionId(mission.getId())
        );

        photoRepository.delete(photo);

        assertFalse(
                photoRepository.existsByMissionId(mission.getId())
        );

        assertTrue(
                photoRepository.findByMissionId(mission.getId()).isEmpty()
        );
    }
}
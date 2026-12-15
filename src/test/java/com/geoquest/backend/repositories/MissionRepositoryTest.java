package com.sapienza.geoquest.backend.repository;

import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class MissionRepositoryTest {

    @Autowired
    private MissionRepository missionRepository;

    @Autowired
    private UserRepository userRepository;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        missionRepository.deleteAll();
        userRepository.deleteAll();

        user = new UserEntity();
        user.setFirebaseUid("firebase-test-123");
        user.setUsername("testuser");
        user.setExperiencePoints(0);
        user.setCompletedMissions(0);

        user = userRepository.save(user);

        MissionEntity photoMission = createMission(
                "Take a photo",
                "PHOTO",
                "EASY",
                "ACTIVE",
                user
        );

        MissionEntity shakeMission = createMission(
                "Shake your phone",
                "SHAKE",
                "MEDIUM",
                "ACTIVE",
                user
        );

        MissionEntity completedMission = createMission(
                "Walk 100 steps",
                "STEPS",
                "EASY",
                "COMPLETED",
                user
        );

        MissionEntity otherUserMission = createMission(
                "Other user's mission",
                "PHOTO",
                "EASY",
                "ACTIVE",
                createOtherUser()
        );

        missionRepository.saveAll(List.of(
                photoMission,
                shakeMission,
                completedMission,
                otherUserMission
        ));
    }

    private UserEntity createOtherUser() {
        UserEntity otherUser = new UserEntity();
        otherUser.setFirebaseUid("firebase-test-456");
        otherUser.setUsername("otheruser");
        otherUser.setExperiencePoints(0);
        otherUser.setCompletedMissions(0);
        return userRepository.save(otherUser);
    }

    private MissionEntity createMission(
            String title,
            String type,
            String difficulty,
            String status,
            UserEntity assignedUser
    ) {
        MissionEntity mission = new MissionEntity();
        mission.setTitle(title);
        mission.setDescription(title + " description");
        mission.setType(type);
        mission.setDifficulty(difficulty);
        mission.setStatus(status);
        mission.setReward(50);
        mission.setUser(assignedUser);
        return mission;
    }

    @Test
    void shouldFindMissionsByUserId() {
        List<MissionEntity> result =
                missionRepository.findByUserId(user.getId());

        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(
                mission -> mission.getUser().getId().equals(user.getId())
        ));
    }

    @Test
    void shouldFindMissionsByUserIdAndStatus() {
        List<MissionEntity> result =
                missionRepository.findByUserIdAndStatus(
                        user.getId(),
                        "ACTIVE"
                );

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(
                mission -> "ACTIVE".equals(mission.getStatus())
        ));
    }

    @Test
    void shouldFindMissionsByUserIdAndDifficulty() {
        List<MissionEntity> result =
                missionRepository.findByUserIdAndDifficulty(
                        user.getId(),
                        "EASY"
                );

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(
                mission -> "EASY".equals(mission.getDifficulty())
        ));
    }

    @Test
    void shouldFindMissionsByUserIdAndType() {
        List<MissionEntity> result =
                missionRepository.findByUserIdAndType(
                        user.getId(),
                        "PHOTO"
                );

        assertEquals(1, result.size());
        assertEquals("Take a photo", result.get(0).getTitle());
    }

    @Test
    void shouldFindMissionsByUserIdAndStatusAndDifficulty() {
        List<MissionEntity> result =
                missionRepository.findByUserIdAndStatusAndDifficulty(
                        user.getId(),
                        "ACTIVE",
                        "EASY"
                );

        assertEquals(1, result.size());
        assertEquals("Take a photo", result.get(0).getTitle());
    }

    @Test
    void shouldFindMissionsByUserIdAndStatusAndType() {
        List<MissionEntity> result =
                missionRepository.findByUserIdAndStatusAndType(
                        user.getId(),
                        "ACTIVE",
                        "SHAKE"
                );

        assertEquals(1, result.size());
        assertEquals("Shake your phone", result.get(0).getTitle());
    }

    @Test
    void shouldFindMissionsByUserIdAndDifficultyAndType() {
        List<MissionEntity> result =
                missionRepository.findByUserIdAndDifficultyAndType(
                        user.getId(),
                        "EASY",
                        "PHOTO"
                );

        assertEquals(1, result.size());
        assertEquals("Take a photo", result.get(0).getTitle());
    }

    @Test
    void shouldFindMissionsByAllFilters() {
        List<MissionEntity> result =
                missionRepository.findByUserIdAndStatusAndDifficultyAndType(
                        user.getId(),
                        "ACTIVE",
                        "EASY",
                        "PHOTO"
                );

        assertEquals(1, result.size());
        assertEquals("Take a photo", result.get(0).getTitle());
    }

    @Test
    void shouldCountMissionsWithStatusDifferentFromCompleted() {
        long result =
                missionRepository.countByUserIdAndStatusNot(
                        user.getId(),
                        "COMPLETED"
                );

        assertEquals(2, result);
    }

    @Test
    void shouldReturnZeroWhenUserHasNoMissions() {
        UserEntity emptyUser = new UserEntity();
        emptyUser.setFirebaseUid("firebase-empty-789");
        emptyUser.setUsername("emptyuser");
        emptyUser.setExperiencePoints(0);
        emptyUser.setCompletedMissions(0);

        emptyUser = userRepository.save(emptyUser);

        assertEquals(
                0,
                missionRepository.countByUserIdAndStatusNot(
                        emptyUser.getId(),
                        "COMPLETED"
                )
        );

        assertTrue(
                missionRepository.findByUserId(emptyUser.getId()).isEmpty()
        );
    }

    @Test
    void shouldNotReturnMissionsBelongingToAnotherUser() {
        List<MissionEntity> result =
                missionRepository.findByUserId(user.getId());

        assertFalse(result.stream().anyMatch(
                mission -> "Other user's mission".equals(mission.getTitle())
        ));
    }
}
package com.sapienza.geoquest.backend.service;

import com.sapienza.geoquest.backend.dto.mission.MissionRequest;
import com.sapienza.geoquest.backend.entity.MissionEntity;
import com.sapienza.geoquest.backend.entity.UserEntity;
import com.sapienza.geoquest.backend.repository.MissionRepository;
import com.sapienza.geoquest.backend.repository.UserRepository;
import com.sapienza.geoquest.backend.service.ai.AiService;
import com.sapienza.geoquest.backend.service.ai.AiServiceHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MissionServiceTest {

    @Mock
    private MissionRepository missionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private AiService aiService;

    @Mock
    private AiServiceHelper aiServiceHelper;

    @InjectMocks
    private MissionService missionService;

    private UserEntity user;
    private MissionEntity mission;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setExperiencePoints(100);
        user.setCompletedMissions(2);

        mission = new MissionEntity();
        mission.setId(1L);
        mission.setUser(user);
        mission.setStatus("ACTIVE");
        mission.setReward(50);
    }

    @Test
    void shouldSearchByAllFilters() {
        List<MissionEntity> missions = List.of(mission);

        when(missionRepository.findByUserIdAndStatusAndDifficultyAndType(
                1L, "ACTIVE", "EASY", "PHOTO"
        )).thenReturn(missions);

        List<MissionEntity> result = missionService.search(
                1L, "ACTIVE", "EASY", "PHOTO"
        );

        assertEquals(missions, result);
        verify(missionRepository).findByUserIdAndStatusAndDifficultyAndType(
                1L, "ACTIVE", "EASY", "PHOTO"
        );
    }

    @Test
    void shouldSearchByStatusAndDifficulty() {
        List<MissionEntity> missions = List.of(mission);

        when(missionRepository.findByUserIdAndStatusAndDifficulty(
                1L, "ACTIVE", "EASY"
        )).thenReturn(missions);

        List<MissionEntity> result = missionService.search(
                1L, "ACTIVE", "EASY", null
        );

        assertEquals(missions, result);
        verify(missionRepository).findByUserIdAndStatusAndDifficulty(
                1L, "ACTIVE", "EASY"
        );
    }

    @Test
    void shouldSearchByStatusAndType() {
        List<MissionEntity> missions = List.of(mission);

        when(missionRepository.findByUserIdAndStatusAndType(
                1L, "ACTIVE", "PHOTO"
        )).thenReturn(missions);

        List<MissionEntity> result = missionService.search(
                1L, "ACTIVE", null, "PHOTO"
        );

        assertEquals(missions, result);
        verify(missionRepository).findByUserIdAndStatusAndType(
                1L, "ACTIVE", "PHOTO"
        );
    }

    @Test
    void shouldSearchByDifficultyAndType() {
        List<MissionEntity> missions = List.of(mission);

        when(missionRepository.findByUserIdAndDifficultyAndType(
                1L, "EASY", "PHOTO"
        )).thenReturn(missions);

        List<MissionEntity> result = missionService.search(
                1L, null, "EASY", "PHOTO"
        );

        assertEquals(missions, result);
        verify(missionRepository).findByUserIdAndDifficultyAndType(
                1L, "EASY", "PHOTO"
        );
    }

    @Test
    void shouldSearchByStatus() {
        List<MissionEntity> missions = List.of(mission);

        when(missionRepository.findByUserIdAndStatus(1L, "ACTIVE"))
                .thenReturn(missions);

        List<MissionEntity> result = missionService.search(
                1L, "ACTIVE", null, null
        );

        assertEquals(missions, result);
        verify(missionRepository).findByUserIdAndStatus(1L, "ACTIVE");
    }

    @Test
    void shouldSearchByDifficulty() {
        List<MissionEntity> missions = List.of(mission);

        when(missionRepository.findByUserIdAndDifficulty(1L, "EASY"))
                .thenReturn(missions);

        List<MissionEntity> result = missionService.search(
                1L, null, "EASY", null
        );

        assertEquals(missions, result);
        verify(missionRepository).findByUserIdAndDifficulty(1L, "EASY");
    }

    @Test
    void shouldSearchByType() {
        List<MissionEntity> missions = List.of(mission);

        when(missionRepository.findByUserIdAndType(1L, "PHOTO"))
                .thenReturn(missions);

        List<MissionEntity> result = missionService.search(
                1L, null, null, "PHOTO"
        );

        assertEquals(missions, result);
        verify(missionRepository).findByUserIdAndType(1L, "PHOTO");
    }

    @Test
    void shouldSearchByUserIdOnly() {
        List<MissionEntity> missions = List.of(mission);

        when(missionRepository.findByUserId(1L))
                .thenReturn(missions);

        List<MissionEntity> result = missionService.search(
                1L, null, null, null
        );

        assertEquals(missions, result);
        verify(missionRepository).findByUserId(1L);
    }

    @Test
    void shouldFindMissionById() {
        when(missionRepository.findById(1L))
                .thenReturn(Optional.of(mission));

        MissionEntity result = missionService.findById(1L);

        assertEquals(mission, result);
    }

    @Test
    void shouldThrowWhenMissionDoesNotExist() {
        when(missionRepository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> missionService.findById(99L)
        );

        assertEquals("Mission not found: 99", exception.getMessage());
    }

    @Test
    void shouldCreateMissionAndSetDefaultStatus() {
        MissionEntity newMission = new MissionEntity();

        when(missionRepository.save(any(MissionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MissionEntity result = missionService.create(newMission);

        assertEquals("ACTIVE", result.getStatus());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
        assertEquals(result.getCreatedAt(), result.getUpdatedAt());

        verify(missionRepository).save(newMission);
    }

    @Test
    void shouldCreateMissionAndPreserveExistingStatus() {
        MissionEntity newMission = new MissionEntity();
        newMission.setStatus("PENDING");

        when(missionRepository.save(any(MissionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MissionEntity result = missionService.create(newMission);

        assertEquals("PENDING", result.getStatus());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
    }

    @Test
    void shouldDeleteMission() {
        when(missionRepository.findById(1L))
                .thenReturn(Optional.of(mission));

        missionService.delete(1L);

        verify(missionRepository).delete(mission);
    }

    @Test
    void shouldCompleteMissionAndUpdateUserStatistics() {
        when(missionRepository.findById(1L))
                .thenReturn(Optional.of(mission));

        when(missionRepository.save(any(MissionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(userRepository.save(any(UserEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MissionEntity result = missionService.complete(1L);

        assertEquals("COMPLETED", result.getStatus());
        assertNotNull(result.getCompletedAt());
        assertNotNull(result.getUpdatedAt());
        assertEquals(150, user.getExperiencePoints());
        assertEquals(3, user.getCompletedMissions());

        verify(userRepository).save(user);
        verify(missionRepository).save(mission);
    }

    @Test
    void shouldReturnAlreadyCompletedMissionWithoutUpdatingUser() {
        mission.setStatus("COMPLETED");

        when(missionRepository.findById(1L))
                .thenReturn(Optional.of(mission));

        MissionEntity result = missionService.complete(1L);

        assertEquals(mission, result);
        verifyNoInteractions(userRepository);
        verify(missionRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCompletingMissionWithoutUser() {
        mission.setUser(null);

        when(missionRepository.findById(1L))
                .thenReturn(Optional.of(mission));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> missionService.complete(1L)
        );

        assertEquals("Mission has no assigned user: 1", exception.getMessage());
        verifyNoInteractions(userRepository);
        verify(missionRepository, never()).save(any());
    }

    @Test
    void shouldCompleteMissionWithNullRewardAndNullUserStatistics() {
        mission.setReward(null);
        user.setExperiencePoints(null);
        user.setCompletedMissions(null);

        when(missionRepository.findById(1L))
                .thenReturn(Optional.of(mission));

        when(missionRepository.save(any(MissionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        missionService.complete(1L);

        assertEquals(0, user.getExperiencePoints());
        assertEquals(1, user.getCompletedMissions());
    }

    @Test
    void shouldSaveAiResult() {
        when(missionRepository.findById(1L))
                .thenReturn(Optional.of(mission));

        when(missionRepository.save(any(MissionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MissionEntity result = missionService.saveAiResult(
                1L,
                true,
                0.95f,
                "Photo successfully verified"
        );

        assertTrue(result.getAiVerified());
        assertEquals(0.95f, result.getAiConfidence());
        assertEquals("Photo successfully verified", result.getAiExplanation());
        assertNotNull(result.getUpdatedAt());

        verify(missionRepository).save(mission);
    }

    @Test
    void shouldGenerateMissionsForUser() {
        MissionRequest request = mock(MissionRequest.class);

        when(userService.findById(1L)).thenReturn(user);
        when(missionRepository.countByUserIdAndStatusNot(1L, "COMPLETED"))
                .thenReturn(2L);
        when(aiService.generateMissions(3, "EASY", 41.9, 12.5))
                .thenReturn("AI response");
        when(aiServiceHelper.parseGeneratedMissions("AI response"))
                .thenReturn(List.of(request, request, request));
        when(missionRepository.save(any(MissionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(request.title()).thenReturn("Take a photo");
        when(request.description()).thenReturn("Take a photo of an object");
        when(request.type()).thenReturn("PHOTO");
        when(request.difficulty()).thenReturn("EASY");
        when(request.reward()).thenReturn(50);
        when(request.targetLatitude()).thenReturn(null);
        when(request.targetLongitude()).thenReturn(null);
        when(request.targetOrientation()).thenReturn(null);
        when(request.targetValue()).thenReturn(null);

        List<MissionEntity> result = missionService.generateForUser(
                1L, 3, "EASY", 41.9, 12.5
        );

        assertEquals(3, result.size());

        for (MissionEntity generated : result) {
            assertEquals(user, generated.getUser());
            assertEquals("Take a photo", generated.getTitle());
            assertEquals("Take a photo of an object", generated.getDescription());
            assertEquals("PHOTO", generated.getType());
            assertEquals("EASY", generated.getDifficulty());
            assertEquals(50, generated.getReward());
            assertEquals("ACTIVE", generated.getStatus());
            assertNotNull(generated.getCreatedAt());
            assertNotNull(generated.getUpdatedAt());
        }

        verify(aiService).generateMissions(3, "EASY", 41.9, 12.5);
        verify(missionRepository, times(3)).save(any(MissionEntity.class));
    }

    @Test
    void shouldNotGenerateMissionsWhenUserHasReachedLimit() {
        when(userService.findById(1L)).thenReturn(user);
        when(missionRepository.countByUserIdAndStatusNot(1L, "COMPLETED"))
                .thenReturn(20L);

        List<MissionEntity> result = missionService.generateForUser(
                1L, 5, "EASY", null, null
        );

        assertTrue(result.isEmpty());
        verifyNoInteractions(aiService, aiServiceHelper);
        verify(missionRepository, never()).save(any());
    }

    @Test
    void shouldLimitGeneratedMissionsToFive() {
        MissionRequest request = mock(MissionRequest.class);

        when(userService.findById(1L)).thenReturn(user);
        when(missionRepository.countByUserIdAndStatusNot(1L, "COMPLETED"))
                .thenReturn(0L);
        when(aiService.generateMissions(5, "EASY", null, null))
                .thenReturn("AI response");
        when(aiServiceHelper.parseGeneratedMissions("AI response"))
                .thenReturn(List.of(request, request, request, request, request));
        when(missionRepository.save(any(MissionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<MissionEntity> result = missionService.generateForUser(
                1L, 10, "EASY", null, null
        );

        assertEquals(5, result.size());
        verify(aiService).generateMissions(5, "EASY", null, null);
    }

    @Test
    void shouldLimitGeneratedMissionsToAvailableSlots() {
        MissionRequest request = mock(MissionRequest.class);

        when(userService.findById(1L)).thenReturn(user);
        when(missionRepository.countByUserIdAndStatusNot(1L, "COMPLETED"))
                .thenReturn(18L);
        when(aiService.generateMissions(2, "MEDIUM", null, null))
                .thenReturn("AI response");
        when(aiServiceHelper.parseGeneratedMissions("AI response"))
                .thenReturn(List.of(request, request));
        when(missionRepository.save(any(MissionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<MissionEntity> result = missionService.generateForUser(
                1L, 5, "MEDIUM", null, null
        );

        assertEquals(2, result.size());
        verify(aiService).generateMissions(2, "MEDIUM", null, null);
    }

    @Test
    void shouldThrowWhenAiGeneratesWrongNumberOfMissions() {
        MissionRequest request = mock(MissionRequest.class);

        when(userService.findById(1L)).thenReturn(user);
        when(missionRepository.countByUserIdAndStatusNot(1L, "COMPLETED"))
                .thenReturn(0L);
        when(aiService.generateMissions(3, "EASY", null, null))
                .thenReturn("AI response");
        when(aiServiceHelper.parseGeneratedMissions("AI response"))
                .thenReturn(List.of(request, request));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> missionService.generateForUser(
                        1L, 3, "EASY", null, null
                )
        );

        assertEquals(
                "AI generated 2 missions instead of 3",
                exception.getMessage()
        );

        verify(missionRepository, never()).save(any());
    }

    @Test
    void shouldPropagateAiGenerationException() {
        when(userService.findById(1L)).thenReturn(user);
        when(missionRepository.countByUserIdAndStatusNot(1L, "COMPLETED"))
                .thenReturn(0L);
        when(aiService.generateMissions(3, "EASY", null, null))
                .thenThrow(new RuntimeException("AI unavailable"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> missionService.generateForUser(
                        1L, 3, "EASY", null, null
                )
        );

        assertEquals("AI unavailable", exception.getMessage());
        verify(missionRepository, never()).save(any());
    }
}
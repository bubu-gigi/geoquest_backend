package com.sapienza.geoquest.backend.repository;

import com.sapienza.geoquest.backend.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private UserEntity firstUser;
    private UserEntity secondUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        firstUser = createUser(
                "firebase-uid-1",
                "userone",
                "userone@example.com"
        );

        secondUser = createUser(
                "firebase-uid-2",
                "usertwo",
                "usertwo@example.com"
        );

        firstUser = userRepository.save(firstUser);
        secondUser = userRepository.save(secondUser);
    }

    private UserEntity createUser(
            String firebaseUid,
            String username,
            String email
    ) {
        UserEntity user = new UserEntity();
        user.setFirebaseUid(firebaseUid);
        user.setUsername(username);
        user.setEmail(email);
        user.setExperiencePoints(0);
        user.setCompletedMissions(0);
        return user;
    }

    @Test
    void shouldFindUserByFirebaseUid() {
        Optional<UserEntity> result =
                userRepository.findByFirebaseUid("firebase-uid-1");

        assertTrue(result.isPresent());
        assertEquals("userone", result.get().getUsername());
        assertEquals("userone@example.com", result.get().getEmail());
    }

    @Test
    void shouldReturnEmptyWhenFirebaseUidDoesNotExist() {
        assertTrue(
                userRepository.findByFirebaseUid("unknown-uid").isEmpty()
        );
    }

    @Test
    void shouldFindUserByUsername() {
        Optional<UserEntity> result =
                userRepository.findByUsername("usertwo");

        assertTrue(result.isPresent());
        assertEquals("firebase-uid-2", result.get().getFirebaseUid());
        assertEquals("usertwo@example.com", result.get().getEmail());
    }

    @Test
    void shouldReturnEmptyWhenUsernameDoesNotExist() {
        assertTrue(
                userRepository.findByUsername("unknown-user").isEmpty()
        );
    }

    @Test
    void shouldFindUserByEmail() {
        Optional<UserEntity> result =
                userRepository.findByEmail("userone@example.com");

        assertTrue(result.isPresent());
        assertEquals("firebase-uid-1", result.get().getFirebaseUid());
        assertEquals("userone", result.get().getUsername());
    }

    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {
        assertTrue(
                userRepository.findByEmail("unknown@example.com").isEmpty()
        );
    }

    @Test
    void shouldCheckIfFirebaseUidExists() {
        assertTrue(
                userRepository.existsByFirebaseUid("firebase-uid-1")
        );
        assertFalse(
                userRepository.existsByFirebaseUid("unknown-uid")
        );
    }

    @Test
    void shouldCheckIfUsernameExists() {
        assertTrue(
                userRepository.existsByUsername("usertwo")
        );
        assertFalse(
                userRepository.existsByUsername("unknown-user")
        );
    }

    @Test
    void shouldCheckIfEmailExists() {
        assertTrue(
                userRepository.existsByEmail("userone@example.com")
        );
        assertFalse(
                userRepository.existsByEmail("unknown@example.com")
        );
    }
}
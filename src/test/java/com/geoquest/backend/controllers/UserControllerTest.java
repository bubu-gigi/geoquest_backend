package com.sapienza.geoquest.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sapienza.geoquest.backend.dto.user.UserCreateRequest;
import com.sapienza.geoquest.backend.dto.user.UserResponse;
import com.sapienza.geoquest.backend.dto.user.UserUpdateRequest;
import com.sapienza.geoquest.backend.entity.UserEntity;
import com.sapienza.geoquest.backend.mapper.UserMapper;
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

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserMapper userMapper;

    @Test
    void shouldFindAllUsers() throws Exception {
        UserEntity user = mock(UserEntity.class);
        UserResponse response = mock(UserResponse.class);

        when(userService.findAll()).thenReturn(List.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(userService).findAll();
        verify(userMapper).toResponse(user);
    }

    @Test
    void shouldReturnEmptyListWhenNoUsersExist() throws Exception {
        when(userService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(userService).findAll();
        verifyNoInteractions(userMapper);
    }

    @Test
    void shouldFindUserById() throws Exception {
        UserEntity user = mock(UserEntity.class);
        UserResponse response = mock(UserResponse.class);

        when(userService.findById(1L)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk());

        verify(userService).findById(1L);
        verify(userMapper).toResponse(user);
    }

    @Test
    void shouldFindUserByFirebaseUid() throws Exception {
        UserEntity user = mock(UserEntity.class);
        UserResponse response = mock(UserResponse.class);

        when(userService.findByFirebaseUid("firebase-uid-123"))
                .thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(get("/api/users/firebase/firebase-uid-123"))
                .andExpect(status().isOk());

        verify(userService).findByFirebaseUid("firebase-uid-123");
        verify(userMapper).toResponse(user);
    }

    @Test
    void shouldCreateUser() throws Exception {
        UserCreateRequest request = new UserCreateRequest(
                "firebase-123",
                "guglielmo",
                "Guglielmo",
                "Rossi",
                "guglielmo@example.com",
                "https://example.com/profile.jpg"
        );

        UserEntity user = mock(UserEntity.class);
        UserResponse response = mock(UserResponse.class);

        when(userService.create(any(UserCreateRequest.class)))
                .thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(userService).create(any(UserCreateRequest.class));
        verify(userMapper).toResponse(user);
    }

    @Test
    void shouldUpdateUser() throws Exception {
        UserUpdateRequest request = new UserUpdateRequest(
                "guglielmo_updated",
                "Guglielmo",
                "Bianchi",
                "https://example.com/new-profile.jpg"
        );

        UserEntity user = mock(UserEntity.class);
        UserResponse response = mock(UserResponse.class);

        when(userService.update(eq(1L), any(UserUpdateRequest.class)))
                .thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(response);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(userService).update(
                eq(1L),
                any(UserUpdateRequest.class)
        );
        verify(userMapper).toResponse(user);
    }

    @Test
    void shouldDeleteUser() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).delete(1L);
        verifyNoInteractions(userMapper);
    }
}
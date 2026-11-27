package com.sapienza.geoquest.backend.controller;

import com.sapienza.geoquest.backend.dto.user.UserCreateRequest;
import com.sapienza.geoquest.backend.dto.user.UserResponse;
import com.sapienza.geoquest.backend.dto.user.UserUpdateRequest;
import com.sapienza.geoquest.backend.mapper.UserMapper;
import com.sapienza.geoquest.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping
    public List<UserResponse> findAll() {

        return userService.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public UserResponse findById(
            @PathVariable Long id
    ) {

        return userMapper.toResponse(
                userService.findById(id)
        );
    }

    @GetMapping("/firebase/{firebaseUid}")
    public UserResponse findByFirebaseUid(
            @PathVariable String firebaseUid
    ) {

        return userMapper.toResponse(
                userService.findByFirebaseUid(firebaseUid)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(
            @RequestBody UserCreateRequest request
    ) {

        return userMapper.toResponse(
                userService.create(request)
        );
    }

    @PutMapping("/{id}")
    public UserResponse update(
            @PathVariable Long id,
            @RequestBody UserUpdateRequest request
    ) {

        return userMapper.toResponse(
                userService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long id
    ) {

        userService.delete(id);
    }
}
package com.sapienza.geoquest.backend.controller;

import com.sapienza.geoquest.backend.dto.photo.PhotoResponse;
import com.sapienza.geoquest.backend.mapper.PhotoMapper;
import com.sapienza.geoquest.backend.service.PhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoService photoService;
    private final PhotoMapper photoMapper;

    @GetMapping
    public List<PhotoResponse> findAll() {
        return photoService.findAll()
                .stream()
                .map(photoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public PhotoResponse findById(
            @PathVariable Long id
    ) {
        return photoMapper.toResponse(
                photoService.findById(id)
        );
    }

    @GetMapping(
            value = "/{id}/content",
            produces = MediaType.IMAGE_JPEG_VALUE
    )
    public byte[] getContent(
            @PathVariable Long id
    ) {
        return photoService.download(id);
    }

    @PostMapping(
            value = "/mission/{missionId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public PhotoResponse create(
            @PathVariable Long missionId,
            @RequestPart("photo") MultipartFile photo,
            @RequestParam(required = false)
            OffsetDateTime capturedAt
    ) {
        return photoMapper.toResponse(
                photoService.create(
                        missionId,
                        photo,
                        capturedAt
                )
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long id
    ) {
        photoService.delete(id);
    }
}
package com.sapienza.geoquest.backend.mapper;

import com.sapienza.geoquest.backend.dto.photo.PhotoResponse;
import com.sapienza.geoquest.backend.entity.PhotoEntity;
import org.springframework.stereotype.Component;

@Component
public class PhotoMapper {

    public PhotoResponse toResponse(
            PhotoEntity entity
    ) {

        return new PhotoResponse(
                entity.getId(),
                entity.getMission().getId(),
                "/api/photos/"
                        + entity.getId()
                        + "/content",
                entity.getCapturedAt(),
                entity.getCreatedAt()
        );
    }
}
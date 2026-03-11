package org.springai.videomonitor.api.dto;

import org.springai.videomonitor.model.Video;
import org.springai.videomonitor.model.VideoStatus;

import java.time.Instant;

public record VideoDto(
        String id,
        String originalFilename,
        String contentType,
        long sizeBytes,
        Instant createdAt,
        VideoStatus status,
        String errorMessage
) {
    public static VideoDto from(Video v) {
        return new VideoDto(
                v.getId(),
                v.getOriginalFilename(),
                v.getContentType(),
                v.getSizeBytes(),
                v.getCreatedAt(),
                v.getStatus(),
                v.getErrorMessage()
        );
    }
}


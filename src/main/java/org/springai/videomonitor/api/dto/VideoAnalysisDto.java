package org.springai.videomonitor.api.dto;

import org.springai.videomonitor.model.VideoAnalysis;

import java.time.Instant;

public record VideoAnalysisDto(
        String videoId,
        Instant analyzedAt,
        String algorithm,
        String resultJson
) {
    public static VideoAnalysisDto from(VideoAnalysis a) {
        return new VideoAnalysisDto(a.getVideoId(), a.getAnalyzedAt(), a.getAlgorithm(), a.getResultJson());
    }
}


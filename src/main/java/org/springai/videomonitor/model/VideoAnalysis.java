package org.springai.videomonitor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "video_analyses")
public class VideoAnalysis {
    @Id
    @Column(length = 64)
    private String videoId;

    @Column(nullable = false)
    private Instant analyzedAt;

    @Column(nullable = false)
    private String algorithm;

    @Lob
    @Column(nullable = false)
    private String resultJson;

    protected VideoAnalysis() {}

    public VideoAnalysis(String videoId, Instant analyzedAt, String algorithm, String resultJson) {
        this.videoId = videoId;
        this.analyzedAt = analyzedAt;
        this.algorithm = algorithm;
        this.resultJson = resultJson;
    }

    public String getVideoId() {
        return videoId;
    }

    public Instant getAnalyzedAt() {
        return analyzedAt;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public String getResultJson() {
        return resultJson;
    }
}


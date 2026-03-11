package org.springai.videomonitor.repo;

import org.springai.videomonitor.model.VideoAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoAnalysisRepository extends JpaRepository<VideoAnalysis, String> {
}


package org.springai.videomonitor.repo;

import org.springai.videomonitor.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Video, String> {
}


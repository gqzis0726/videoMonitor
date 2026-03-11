package org.springai.videomonitor.service;

import org.springai.videomonitor.model.Video;
import org.springai.videomonitor.model.VideoAnalysis;
import org.springai.videomonitor.model.VideoStatus;
import org.springai.videomonitor.repo.VideoAnalysisRepository;
import org.springai.videomonitor.repo.VideoRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class VideoService {
    private final VideoRepository videoRepository;
    private final VideoAnalysisRepository analysisRepository;
    private final StorageService storageService;
    private final IdService idService;
    private final VideoAnalyzer analyzer;

    public VideoService(VideoRepository videoRepository,
                        VideoAnalysisRepository analysisRepository,
                        StorageService storageService,
                        IdService idService,
                        VideoAnalyzer analyzer) {
        this.videoRepository = videoRepository;
        this.analysisRepository = analysisRepository;
        this.storageService = storageService;
        this.idService = idService;
        this.analyzer = analyzer;
    }

    @Transactional
    public Video upload(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("file is empty");
        }
        String id = idService.newId();
        String filename = file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename();
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        Video video = new Video(id, filename, contentType, file.getSize(), Instant.now(), VideoStatus.UPLOADED);
        videoRepository.save(video);
        try (var in = file.getInputStream()) {
            storageService.saveVideo(id, in);
        }
        return video;
    }

    public List<Video> list() {
        return videoRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .toList();
    }

    public Video get(String id) {
        return videoRepository.findById(id).orElseThrow(() -> new NoSuchElementException("video not found"));
    }

    public Resource getVideoResource(String id) {
        Path path = storageService.videoFile(id);
        if (!Files.exists(path)) {
            throw new NoSuchElementException("video file not found");
        }
        return new FileSystemResource(path);
    }

    public VideoAnalysis getAnalysis(String id) {
        return analysisRepository.findById(id).orElseThrow(() -> new NoSuchElementException("analysis not found"));
    }

    @Transactional
    public void requestAnalyze(String id) {
        Video v = get(id);
        if (v.getStatus() == VideoStatus.ANALYZING) return;
        v.setStatus(VideoStatus.ANALYZING);
        v.setErrorMessage(null);
        videoRepository.save(v);
        analyzeAsync(id);
    }

    @Async("videoAnalyzerExecutor")
    @Transactional
    public void analyzeAsync(String id) {
        Video v = videoRepository.findById(id).orElse(null);
        if (v == null) return;
        try {
            Path path = storageService.videoFile(id);
            if (!Files.exists(path)) {
                v.setStatus(VideoStatus.FAILED);
                v.setErrorMessage("video file missing");
                videoRepository.save(v);
                return;
            }
            VideoAnalyzer.AnalysisResult r = analyzer.analyze(path);
            analysisRepository.save(new VideoAnalysis(id, Instant.now(), r.algorithm(), r.resultJson()));
            v.setStatus(VideoStatus.ANALYZED);
            v.setErrorMessage(null);
            videoRepository.save(v);
        } catch (Exception e) {
            v.setStatus(VideoStatus.FAILED);
            v.setErrorMessage(e.getMessage());
            videoRepository.save(v);
        }
    }
}


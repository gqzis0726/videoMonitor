package org.springai.videomonitor.service;

import org.springai.videomonitor.config.AppProperties;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class StorageService {
    private final Path root;

    public StorageService(AppProperties properties) {
        this.root = Path.of(properties.getStorage().getRoot()).toAbsolutePath().normalize();
    }

    public Path videoDir(String videoId) {
        return root.resolve("videos").resolve(videoId);
    }

    public Path videoFile(String videoId) {
        return videoDir(videoId).resolve("original");
    }

    public Path analysisDir(String videoId) {
        return root.resolve("analyses").resolve(videoId);
    }

    public void ensureBaseDirs() throws IOException {
        Files.createDirectories(root);
        Files.createDirectories(root.resolve("videos"));
        Files.createDirectories(root.resolve("analyses"));
        Files.createDirectories(root.resolve("db"));
    }

    public Path saveVideo(String videoId, InputStream in) throws IOException {
        ensureBaseDirs();
        Path dir = videoDir(videoId);
        Files.createDirectories(dir);
        Path target = videoFile(videoId);
        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        return target;
    }
}


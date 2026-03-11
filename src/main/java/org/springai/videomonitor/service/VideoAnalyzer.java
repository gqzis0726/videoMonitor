package org.springai.videomonitor.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

@Service
public class VideoAnalyzer {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public record AnalysisResult(String algorithm, String resultJson) {}

    public AnalysisResult analyze(Path videoPath) throws Exception {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("analyzedAt", Instant.now().toString());
        root.put("fileSizeBytes", Files.size(videoPath));
        root.put("sha256", sha256(videoPath));

        Optional<ObjectNode> ffprobe = tryFfprobe(videoPath);
        ffprobe.ifPresent(n -> root.set("ffprobe", n));

        // Minimal "motion score" demo:
        // If ffmpeg is available, we sample a few frames and compute a naive byte-diff score between adjacent frames.
        // If not available, we just return file hash + size as baseline metadata.
        Optional<ObjectNode> motion = tryMotionScore(videoPath);
        motion.ifPresent(n -> root.set("motion", n));

        String algorithm = motion.isPresent() ? "ffmpeg-sample-motion-v1" : "metadata-v1";
        return new AnalysisResult(algorithm, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(root));
    }

    private String sha256(Path path) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (var in = Files.newInputStream(path)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                md.update(buf, 0, n);
            }
        }
        return HexFormat.of().formatHex(md.digest());
    }

    private Optional<ObjectNode> tryFfprobe(Path videoPath) {
        List<String> cmd = List.of(
                "ffprobe",
                "-v", "error",
                "-print_format", "json",
                "-show_format",
                "-show_streams",
                videoPath.toAbsolutePath().toString()
        );
        return runJsonCommand(cmd);
    }

    private Optional<ObjectNode> tryMotionScore(Path videoPath) {
        try {
            Path tmpDir = Files.createTempDirectory("videomonitor-frames-");
            try {
                // Extract a few scaled frames (1 fps, max 10 frames) as raw PPM for easy byte compare.
                // Note: This is a demo; for real CV you would use OpenCV/JavaCV etc.
                Path outPattern = tmpDir.resolve("frame-%03d.ppm");
                List<String> cmd = List.of(
                        "ffmpeg",
                        "-hide_banner",
                        "-loglevel", "error",
                        "-i", videoPath.toAbsolutePath().toString(),
                        "-vf", "fps=1,scale=320:-1",
                        "-vframes", "10",
                        outPattern.toAbsolutePath().toString()
                );
                int code = runCommand(cmd);
                if (code != 0) return Optional.empty();

                var frames = Files.list(tmpDir)
                        .filter(p -> p.getFileName().toString().endsWith(".ppm"))
                        .sorted()
                        .toList();
                if (frames.size() < 2) return Optional.empty();

                double total = 0.0;
                int pairs = 0;
                for (int i = 1; i < frames.size(); i++) {
                    byte[] a = Files.readAllBytes(frames.get(i - 1));
                    byte[] b = Files.readAllBytes(frames.get(i));
                    total += byteDiffRatio(a, b);
                    pairs++;
                }
                double avg = pairs == 0 ? 0.0 : total / pairs;

                ObjectNode node = objectMapper.createObjectNode();
                node.put("frames", frames.size());
                node.put("avgByteDiffRatio", avg);
                return Optional.of(node);
            } finally {
                try (var s = Files.walk(tmpDir)) {
                    s.sorted((a, b) -> b.getNameCount() - a.getNameCount()).forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                    });
                } catch (IOException ignored) {}
            }
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private double byteDiffRatio(byte[] a, byte[] b) {
        int n = Math.min(a.length, b.length);
        if (n == 0) return 0.0;
        long diff = 0;
        for (int i = 0; i < n; i++) {
            diff += Math.abs((a[i] & 0xff) - (b[i] & 0xff));
        }
        double max = 255.0 * n;
        return diff / max;
    }

    private Optional<ObjectNode> runJsonCommand(List<String> cmd) {
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            int code = p.waitFor();
            if (code != 0) return Optional.empty();
            return Optional.of((ObjectNode) objectMapper.readTree(sb.toString()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private int runCommand(List<String> cmd) throws IOException, InterruptedException {
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            while (br.readLine() != null) {
                // swallow
            }
        }
        return p.waitFor();
    }
}


package org.springai.videomonitor.api;

import org.springai.videomonitor.api.dto.VideoAnalysisDto;
import org.springai.videomonitor.api.dto.VideoDto;
import org.springai.videomonitor.model.Video;
import org.springai.videomonitor.service.VideoService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {
    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VideoDto upload(@RequestPart("file") MultipartFile file) throws Exception {
        Video v = videoService.upload(file);
        return VideoDto.from(v);
    }

    @GetMapping
    public List<VideoDto> list() {
        return videoService.list().stream().map(VideoDto::from).toList();
    }

    @GetMapping("/{id}")
    public VideoDto get(@PathVariable String id) {
        return VideoDto.from(videoService.get(id));
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> file(@PathVariable String id) {
        Video v = videoService.get(id);
        Resource r = videoService.getVideoResource(id);
        MediaType mt;
        try {
            mt = v.getContentType() == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(v.getContentType());
        } catch (Exception e) {
            mt = MediaType.APPLICATION_OCTET_STREAM;
        }
        return ResponseEntity.ok()
                .contentType(mt)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + v.getOriginalFilename().replace("\"", "") + "\"")
                .body(r);
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<Void> analyze(@PathVariable String id) {
        videoService.requestAnalyze(id);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{id}/analysis")
    public VideoAnalysisDto analysis(@PathVariable String id) {
        return VideoAnalysisDto.from(videoService.getAnalysis(id));
    }
}


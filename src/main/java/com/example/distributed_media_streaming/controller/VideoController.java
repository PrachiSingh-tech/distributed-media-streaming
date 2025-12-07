package com.example.distributed_media_streaming.controller;



import com.example.distributed_media_streaming.model.Video;
import com.example.distributed_media_streaming.service.VideoService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Controller
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    // Home page: list videos + upload form
    @GetMapping("/")
    public String index(Model model) {
        List<Video> videos = videoService.getAllVideos();
        model.addAttribute("videos", videos);
        return "index";
    }

    // Watch page
    @GetMapping("/watch/{id}")
    public String watch(@PathVariable Long id, Model model) {
        Video video = videoService.getVideo(id);
        model.addAttribute("video", video);
        return "watch";
    }

    // Handle upload
    @PostMapping("/upload")
    public String handleUpload(@RequestParam("file") MultipartFile file,
                               @RequestParam("title") String title) {
        try {
            videoService.saveVideo(file, title);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/";
    }

    // Stream video (used by <video> tag)
    @GetMapping("/stream/{id}")
    @ResponseBody
    public ResponseEntity<Resource> streamVideo(@PathVariable Long id) throws MalformedURLException {
        Video video = videoService.getVideo(id);
        Path filePath = videoService.getVideoFilePath(video);

        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        UrlResource resource = new UrlResource(filePath.toUri());
        String contentType = video.getContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline;filename=\"" + video.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }

    // Simple API to get list (optional)
    @GetMapping("/api/videos")
    @ResponseBody
    public List<Video> getAllVideosApi() {
        return videoService.getAllVideos();
    }
}


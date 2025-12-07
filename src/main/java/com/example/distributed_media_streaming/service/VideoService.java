package com.example.distributed_media_streaming.service;



import com.example.distributed_media_streaming.model.Video;
import com.example.distributed_media_streaming.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class VideoService {

    private final VideoRepository videoRepository;
    private final Path uploadPath;

    public VideoService(VideoRepository videoRepository,
                        @Value("${media.upload-dir}") String uploadDir) throws IOException {
        this.videoRepository = videoRepository;
        this.uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    public List<Video> getAllVideos() {
        return videoRepository.findAll();
    }

    public Video getVideo(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found with id " + id));
    }

    public Video saveVideo(MultipartFile file, String title) throws IOException {
        if (title == null || title.isBlank()) {
            title = file.getOriginalFilename();
        }

        String randomName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path target = uploadPath.resolve(randomName);

        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        Video video = new Video(title, randomName, file.getContentType(), file.getSize());
        return videoRepository.save(video);
    }

    public Path getVideoFilePath(Video video) {
        return uploadPath.resolve(video.getFileName());
    }
}


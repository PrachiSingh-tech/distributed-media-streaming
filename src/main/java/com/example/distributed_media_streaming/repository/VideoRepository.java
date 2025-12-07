package com.example.distributed_media_streaming.repository;



import com.example.distributed_media_streaming.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Video, Long> {
}


package com.devconnect.DevConnect.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(
        Long id,
        Long developerId,
        String title,
        String description,
        String repoUrl,
        String liveUrl,
        List<String> techStack,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {}

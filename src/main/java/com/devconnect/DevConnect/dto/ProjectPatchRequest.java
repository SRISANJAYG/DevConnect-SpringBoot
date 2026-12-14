package com.devconnect.DevConnect.dto;

import java.util.List;

public record ProjectPatchRequest(
        Long developerId,
        String title,
        String description,
        String repoUrl,
        String liveUrl,
        List<String> techStack) {}

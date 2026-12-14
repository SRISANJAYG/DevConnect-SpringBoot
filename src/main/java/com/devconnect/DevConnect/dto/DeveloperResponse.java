package com.devconnect.DevConnect.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DeveloperResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        String linkedInURL,
        String githubInURL,
        Double yearsOfExperience,
        LocalDateTime createdAt) {}

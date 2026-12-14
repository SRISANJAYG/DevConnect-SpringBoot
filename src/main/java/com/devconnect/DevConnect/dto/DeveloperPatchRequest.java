package com.devconnect.DevConnect.dto;

import java.util.List;

public record DeveloperPatchRequest(
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        String linkedInURL,
        String githubInURL,
        Double yearsOfExperience) {}

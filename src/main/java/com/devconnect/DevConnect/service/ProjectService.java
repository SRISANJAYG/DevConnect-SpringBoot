package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.*;

import java.util.List;

public interface ProjectService {
    List<ProjectResponse> list();

    ProjectResponse get(Long id);

    List<ProjectResponse> search(String skill);

    ProjectResponse create(ProjectRequest request);

    ProjectResponse update(Long id, ProjectRequest request);

    ProjectResponse patch(Long id, ProjectPatchRequest request);

    List<ProjectResponse> byDeveloper(Long id);

    boolean deleteProject(Long id);
}

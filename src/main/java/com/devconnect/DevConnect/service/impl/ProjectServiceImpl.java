package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.*;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.service.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository repo;
    private final DeveloperRepository developers;

    public ProjectServiceImpl(ProjectRepository repo, DeveloperRepository developers) {
        this.repo = repo;
        this.developers = developers;
    }

    private Project entity(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private ProjectResponse map(Project e) {
        return new ProjectResponse(
                e.getId(),
                e.getDeveloperId(),
                e.getTitle(),
                e.getDescription(),
                e.getRepoUrl(),
                e.getLiveUrl(),
                List.copyOf(e.getTechStack()),
                e.getCreatedAt(),
                e.getUpdatedAt());
    }

    public List<ProjectResponse> list() {
        return repo.findAll().stream().map(this::map).toList();
    }

    public ProjectResponse get(Long id) {
        return map(entity(id));
    }

    public List<ProjectResponse> search(String skill) {
        return repo.findBySkill(skill).stream().map(this::map).toList();
    }

    private ProjectResponse save(Project e) {
        e.setUpdatedAt(java.time.LocalDateTime.now());
        return map(repo.saveAndFlush(e));
    }

    private void apply(Project e, ProjectRequest r) {
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setRepoUrl(r.repoUrl());
        e.setLiveUrl(r.liveUrl());
        e.setTechStack(r.techStack());
        e.setDeveloper(
                developers
                        .findById(r.developerId() == null ? -1L : r.developerId())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Developer not found")));
    }

    public ProjectResponse create(ProjectRequest r) {
        Project e = new Project();
        apply(e, r);
        return save(e);
    }

    public ProjectResponse update(Long id, ProjectRequest r) {
        Project e = entity(id);
        apply(e, r);
        return save(e);
    }

    public ProjectResponse patch(Long id, ProjectPatchRequest r) {
        Project e = entity(id);
        if (r.title() != null) e.setTitle(r.title());
        if (r.description() != null) e.setDescription(r.description());
        if (r.repoUrl() != null) e.setRepoUrl(r.repoUrl());
        if (r.liveUrl() != null) e.setLiveUrl(r.liveUrl());
        if (r.techStack() != null) e.setTechStack(r.techStack());
        if (r.developerId() != null) {
            e.setDeveloper(
                    developers
                            .findById(r.developerId() == null ? -1L : r.developerId())
                            .orElseThrow(
                                    () ->
                                            new ResponseStatusException(
                                                    HttpStatus.NOT_FOUND, "Developer not found")));
        }
        return save(e);
    }

    public List<ProjectResponse> byDeveloper(Long id) {
        if (!developers.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return repo.findByDeveloper_Id(id).stream().map(this::map).toList();
    }

    public boolean deleteProject(Long id) {
        repo.delete(entity(id));
        return true;
    }
}

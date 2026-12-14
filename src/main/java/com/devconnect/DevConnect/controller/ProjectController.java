package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.*;
import com.devconnect.DevConnect.service.*;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProjectResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ProjectResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/search")
    public List<ProjectResponse> search(@RequestParam String skill) {
        return service.search(skill);
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@RequestBody ProjectRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));
    }

    @PutMapping("/{id}")
    public ProjectResponse update(@PathVariable Long id, @RequestBody ProjectRequest r) {
        return service.update(id, r);
    }

    @PatchMapping("/{id}")
    public ProjectResponse patch(@PathVariable Long id, @RequestBody ProjectPatchRequest r) {
        return service.patch(id, r);
    }

    @GetMapping("/developer/{developerId}")
    public List<ProjectResponse> byDeveloper(@PathVariable Long developerId) {
        return service.byDeveloper(developerId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteProject(id);
    }
}

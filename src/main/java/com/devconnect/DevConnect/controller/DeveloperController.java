package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.*;
import com.devconnect.DevConnect.service.*;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;

    public DeveloperController(DeveloperService service) {
        this.service = service;
    }

    @GetMapping
    public List<DeveloperResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public DeveloperResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/search")
    public List<DeveloperResponse> search(@RequestParam String skill) {
        return service.search(skill);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> create(@RequestBody DeveloperRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));
    }

    @PutMapping("/{id}")
    public DeveloperResponse update(@PathVariable Long id, @RequestBody DeveloperRequest r) {
        return service.update(id, r);
    }

    @PatchMapping("/{id}")
    public DeveloperResponse patch(@PathVariable Long id, @RequestBody DeveloperPatchRequest r) {
        return service.patch(id, r);
    }
}

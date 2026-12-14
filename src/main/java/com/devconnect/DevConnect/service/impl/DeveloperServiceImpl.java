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
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository repo;
    private final DeveloperRepository developers;

    public DeveloperServiceImpl(DeveloperRepository repo, DeveloperRepository developers) {
        this.repo = repo;
        this.developers = developers;
    }

    private Developer entity(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private DeveloperResponse map(Developer e) {
        return new DeveloperResponse(
                e.getId(),
                e.getName(),
                e.getEmail(),
                e.getPhoneNumber(),
                e.getBio(),
                e.getCity(),
                List.copyOf(e.getSkills()),
                e.getLinkedInURL(),
                e.getGithubInURL(),
                e.getYearsOfExperience(),
                e.getCreatedAt());
    }

    public List<DeveloperResponse> list() {
        return repo.findAll().stream().map(this::map).toList();
    }

    public DeveloperResponse get(Long id) {
        return map(entity(id));
    }

    public List<DeveloperResponse> search(String skill) {
        return repo.findBySkill(skill).stream().map(this::map).toList();
    }

    private DeveloperResponse save(Developer e) {
        if (e.getEmail() != null)
            e.setEmail(e.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        if (e.getEmail() == null || e.getEmail().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email required");
        try {
            if (repo.existsByEmailIgnoreCaseAndIdNot(
                            e.getEmail(), e.getId() == null ? -1L : e.getId())
                    || (e.getPhoneNumber() != null
                            && repo.existsByPhoneNumberAndIdNot(
                                    e.getPhoneNumber(), e.getId() == null ? -1L : e.getId())))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate email or phone");
            return map(repo.saveAndFlush(e));
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate email or phone", ex);
        }
    }

    private void apply(Developer e, DeveloperRequest r) {
        e.setName(r.name());
        e.setEmail(r.email());
        e.setPhoneNumber(r.phoneNumber());
        e.setBio(r.bio());
        e.setCity(r.city());
        e.setSkills(r.skills());
        e.setLinkedInURL(r.linkedInURL());
        e.setGithubInURL(r.githubInURL());
        e.setYearsOfExperience(r.yearsOfExperience());
    }

    public DeveloperResponse create(DeveloperRequest r) {
        Developer e = new Developer();
        apply(e, r);
        return save(e);
    }

    public DeveloperResponse update(Long id, DeveloperRequest r) {
        Developer e = entity(id);
        apply(e, r);
        return save(e);
    }

    public DeveloperResponse patch(Long id, DeveloperPatchRequest r) {
        Developer e = entity(id);
        if (r.name() != null) e.setName(r.name());
        if (r.email() != null) e.setEmail(r.email());
        if (r.phoneNumber() != null) e.setPhoneNumber(r.phoneNumber());
        if (r.bio() != null) e.setBio(r.bio());
        if (r.city() != null) e.setCity(r.city());
        if (r.skills() != null) e.setSkills(r.skills());
        if (r.linkedInURL() != null) e.setLinkedInURL(r.linkedInURL());
        if (r.githubInURL() != null) e.setGithubInURL(r.githubInURL());
        if (r.yearsOfExperience() != null) e.setYearsOfExperience(r.yearsOfExperience());
        return save(e);
    }
}

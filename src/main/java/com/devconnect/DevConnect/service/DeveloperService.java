package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.*;

import java.util.List;

public interface DeveloperService {
    List<DeveloperResponse> list();

    DeveloperResponse get(Long id);

    List<DeveloperResponse> search(String skill);

    DeveloperResponse create(DeveloperRequest request);

    DeveloperResponse update(Long id, DeveloperRequest request);

    DeveloperResponse patch(Long id, DeveloperPatchRequest request);
}

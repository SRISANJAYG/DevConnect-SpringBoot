package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByDeveloper_Id(Long developerId);

    @Query("select distinct e from Project e join e.techStack s where lower(s) = lower(:skill)")
    List<Project> findBySkill(@Param("skill") String skill);
}

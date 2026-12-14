package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    @Query("select distinct e from Developer e join e.skills s where lower(s) = lower(:skill)")
    List<Developer> findBySkill(@Param("skill") String skill);
}

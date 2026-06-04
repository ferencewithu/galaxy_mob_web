package com.github.ferencewithu.galaxy_mob_web.dao;

import com.github.ferencewithu.galaxy_mob_web.entity.TeacherApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherApplicationRepository extends JpaRepository<TeacherApplication, Long> {

    List<TeacherApplication> findByStatus(Integer status);

    Optional<TeacherApplication> findByUserId(Long userId);
}

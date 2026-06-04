package com.github.ferencewithu.galaxy_mob_web.dao;

import com.github.ferencewithu.galaxy_mob_web.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByDateBetween(LocalDate start, LocalDate end);
}

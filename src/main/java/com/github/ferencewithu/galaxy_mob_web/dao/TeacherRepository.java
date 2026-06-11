package com.github.ferencewithu.galaxy_mob_web.dao;

import com.github.ferencewithu.galaxy_mob_web.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByUserId(Long userId);

    List<Teacher> findByUserIdIn(Collection<Long> userIds);
}

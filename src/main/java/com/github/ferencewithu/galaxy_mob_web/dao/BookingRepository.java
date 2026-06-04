package com.github.ferencewithu.galaxy_mob_web.dao;

import com.github.ferencewithu.galaxy_mob_web.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    List<Booking> findByCourseIdIn(List<Long> courseIds);

    long countByCourseId(Long courseId);

    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    @Transactional
    void deleteByUserIdAndCourseId(Long userId, Long courseId);
}

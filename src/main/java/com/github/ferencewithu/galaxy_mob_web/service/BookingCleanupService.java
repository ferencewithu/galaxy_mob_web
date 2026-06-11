package com.github.ferencewithu.galaxy_mob_web.service;

import com.github.ferencewithu.galaxy_mob_web.dao.BookingRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.CourseRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.SubscribeStatusRepository;
import com.github.ferencewithu.galaxy_mob_web.entity.Booking;
import com.github.ferencewithu.galaxy_mob_web.entity.Course;
import com.github.ferencewithu.galaxy_mob_web.entity.SubscribeStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookingCleanupService {

    private static final Map<Integer, LocalTime> SLOT_END = Map.of(
            1, LocalTime.of(18, 30),
            2, LocalTime.of(20, 0),
            3, LocalTime.of(21, 30)
    );

    private final BookingRepository bookingRepo;
    private final CourseRepository courseRepo;
    private final SubscribeStatusRepository subscribeStatusRepo;

    public BookingCleanupService(BookingRepository bookingRepo,
                                  CourseRepository courseRepo,
                                  SubscribeStatusRepository subscribeStatusRepo) {
        this.bookingRepo = bookingRepo;
        this.courseRepo = courseRepo;
        this.subscribeStatusRepo = subscribeStatusRepo;
    }

    // runs every 10 minutes
    @Scheduled(fixedDelay = 600_000)
    @Transactional
    public void cleanExpiredBookings() {
        LocalDateTime now = LocalDateTime.now();

        // find all courses up to and including today that could have ended
        List<Course> candidates = courseRepo.findByDateBetween(
                LocalDate.of(2000, 1, 1), LocalDate.now());

        List<Long> endedCourseIds = candidates.stream()
                .filter(c -> {
                    LocalTime end = SLOT_END.getOrDefault(c.getTime(), LocalTime.of(21, 30));
                    return now.isAfter(LocalDateTime.of(c.getDate(), end));
                })
                .map(Course::getCourseId)
                .collect(Collectors.toList());

        if (endedCourseIds.isEmpty()) return;

        List<Booking> expiredBookings = bookingRepo.findByCourseIdIn(endedCourseIds);
        if (expiredBookings.isEmpty()) return;

        // restore count for count-based subscribers before deleting
        for (Booking b : expiredBookings) {
            Optional<SubscribeStatus> statusOpt = subscribeStatusRepo.findByUserId(b.getUserId());
            statusOpt.ifPresent(status -> {
                if (status.getCount() > 0) {
                    status.setCount(status.getCount() + 1);
                    subscribeStatusRepo.save(status);
                }
            });
        }

        bookingRepo.deleteAll(expiredBookings);
    }
}

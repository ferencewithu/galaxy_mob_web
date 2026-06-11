package com.github.ferencewithu.galaxy_mob_web.service;

import com.github.ferencewithu.galaxy_mob_web.dao.AccountRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.BookingRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.CourseRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.SubscribeStatusRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.TeacherRepository;
import com.github.ferencewithu.galaxy_mob_web.entity.Account;
import com.github.ferencewithu.galaxy_mob_web.entity.Teacher;
import com.github.ferencewithu.galaxy_mob_web.dto.BookingRequest;
import com.github.ferencewithu.galaxy_mob_web.dto.CourseDto;
import com.github.ferencewithu.galaxy_mob_web.dto.SubscriptionStatusResponse;
import com.github.ferencewithu.galaxy_mob_web.entity.Booking;
import com.github.ferencewithu.galaxy_mob_web.entity.Course;
import com.github.ferencewithu.galaxy_mob_web.entity.SubscribeStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courseRepo;
    private final BookingRepository bookingRepo;
    private final SubscribeStatusRepository subscribeStatusRepo;
    private final TeacherRepository teacherRepo;
    private final AccountRepository accountRepo;
    private final AuthService authService;

    public CourseService(CourseRepository courseRepo, BookingRepository bookingRepo,
                         SubscribeStatusRepository subscribeStatusRepo,
                         TeacherRepository teacherRepo, AccountRepository accountRepo,
                         AuthService authService) {
        this.courseRepo = courseRepo;
        this.bookingRepo = bookingRepo;
        this.subscribeStatusRepo = subscribeStatusRepo;
        this.teacherRepo = teacherRepo;
        this.accountRepo = accountRepo;
        this.authService = authService;
    }

    // slot end times: 1->18:30, 2->20:00, 3->21:30
    private static final Map<Integer, LocalTime> SLOT_END = Map.of(
            1, LocalTime.of(18, 30),
            2, LocalTime.of(20, 0),
            3, LocalTime.of(21, 30)
    );

    private boolean isCourseEnded(LocalDate date, int timeSlot) {
        LocalTime end = SLOT_END.getOrDefault(timeSlot, LocalTime.of(21, 30));
        return LocalDateTime.now().isAfter(LocalDateTime.of(date, end));
    }

    public Map<String, Map<Integer, List<CourseDto>>> getWeekCourses(String authHeader, String startDate, String endDate) {
        long userId = authService.resolveUserId(authHeader);
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        List<Course> courses = courseRepo.findByDateBetween(start, end);
        List<Long> courseIds = courses.stream().map(Course::getCourseId).collect(Collectors.toList());

        List<Booking> allBookings = bookingRepo.findByCourseIdIn(courseIds);
        Map<Long, Long> bookedCountMap = allBookings.stream()
                .collect(Collectors.groupingBy(Booking::getCourseId, Collectors.counting()));
        Set<Long> userBookedSet = allBookings.stream()
                .filter(b -> b.getUserId().equals(userId))
                .map(Booking::getCourseId)
                .collect(Collectors.toSet());

        // build teacher info maps keyed by teacher.user_id
        List<Long> teacherUserIds = courses.stream().map(Course::getTeacherId).distinct().collect(Collectors.toList());
        Map<Long, Teacher> teacherMap = teacherRepo.findByUserIdIn(teacherUserIds).stream()
                .collect(Collectors.toMap(Teacher::getUserId, t -> t));
        Map<Long, Account> accountMap = accountRepo.findAllById(teacherUserIds).stream()
                .collect(Collectors.toMap(Account::getUserId, a -> a));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Map<String, Map<Integer, List<CourseDto>>> result = new LinkedHashMap<>();
        for (Course c : courses) {
            String dateKey = c.getDate().format(fmt);
            long booked = bookedCountMap.getOrDefault(c.getCourseId(), 0L);
            Teacher teacher = teacherMap.get(c.getTeacherId());
            Account account = accountMap.get(c.getTeacherId());
            String teacherName = account != null ? account.getUserName() : null;
            String teacherDescribe = teacher != null ? teacher.getDescription() : null;
            boolean past = isCourseEnded(c.getDate(), c.getTime());
            CourseDto dto = new CourseDto(c.getCourseId(), dateKey, c.getTime(), c.getLocation(),
                    c.getSubject(), c.getTeacherId(), c.getCapacity(), (int) booked,
                    userBookedSet.contains(c.getCourseId()), teacherName, teacherDescribe, past);
            result.computeIfAbsent(dateKey, k -> new LinkedHashMap<>())
                  .computeIfAbsent(c.getTime(), k -> new ArrayList<>())
                  .add(dto);
        }
        return result;
    }

    public List<CourseDto> getMyBookings(String authHeader) {
        long userId = authService.resolveUserId(authHeader);
        List<Booking> bookings = bookingRepo.findByUserId(userId);
        List<Long> courseIds = bookings.stream().map(Booking::getCourseId).collect(Collectors.toList());
        List<Course> courses = courseRepo.findAllById(courseIds);

        List<Long> teacherUserIds = courses.stream().map(Course::getTeacherId).distinct().collect(Collectors.toList());
        Map<Long, Teacher> teacherMap = teacherRepo.findByUserIdIn(teacherUserIds).stream()
                .collect(Collectors.toMap(Teacher::getUserId, t -> t));
        Map<Long, Account> accountMap = accountRepo.findAllById(teacherUserIds).stream()
                .collect(Collectors.toMap(Account::getUserId, a -> a));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return courses.stream().map(c -> {
            Teacher teacher = teacherMap.get(c.getTeacherId());
            Account account = accountMap.get(c.getTeacherId());
            return new CourseDto(
                    c.getCourseId(),
                    c.getDate().format(fmt),
                    c.getTime(), c.getLocation(), c.getSubject(), c.getTeacherId(), c.getCapacity(),
                    (int) bookingRepo.countByCourseId(c.getCourseId()),
                    true,
                    account != null ? account.getUserName() : null,
                    teacher != null ? teacher.getDescription() : null,
                    isCourseEnded(c.getDate(), c.getTime())
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    public void createBooking(String authHeader, BookingRequest req) {
        long userId = authService.resolveUserId(authHeader);
        int userRole = authService.resolveUserRole(authHeader);

        if (bookingRepo.existsByUserIdAndCourseId(userId, req.getCourse_id())) {
            throw new IllegalStateException("Already booked");
        }

        Course course = courseRepo.findById(req.getCourse_id())
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));

        if (isCourseEnded(course.getDate(), course.getTime())) {
            throw new IllegalStateException("Course has already ended");
        }

        long bookedCount = bookingRepo.countByCourseId(req.getCourse_id());
        if (bookedCount >= course.getCapacity()) {
            throw new IllegalStateException("Course is full");
        }

        if (userRole != 1) {
            SubscribeStatus status = subscribeStatusRepo.findByUserId(userId)
                    .orElseThrow(() -> new IllegalStateException("No subscription"));
            if (status.getValidity() <= 0 && status.getCount() <= 0) {
                throw new IllegalStateException("No valid subscription");
            }
            bookingRepo.save(new Booking(null, userId, req.getCourse_id()));
            // deduct count if count-based subscription
            if (status.getCount() > 0) {
                status.setCount(status.getCount() - 1);
                subscribeStatusRepo.save(status);
            }
        } else {
            bookingRepo.save(new Booking(null, userId, req.getCourse_id()));
        }
    }

    @Transactional
    public void cancelBooking(String authHeader, BookingRequest req) {
        long userId = authService.resolveUserId(authHeader);
        int userRole = authService.resolveUserRole(authHeader);

        bookingRepo.deleteByUserIdAndCourseId(userId, req.getCourse_id());

        if (userRole != 1) {
            subscribeStatusRepo.findByUserId(userId).ifPresent(status -> {
                // only restore count for count-based subscriptions (count > 0 means a session was deducted)
                if (status.getCount() > 0) {
                    status.setCount(status.getCount() + 1);
                    subscribeStatusRepo.save(status);
                }
            });
        }
    }

    public SubscriptionStatusResponse getSubscriptionStatus(String authHeader) {
        long userId = authService.resolveUserId(authHeader);
        int userRole = authService.resolveUserRole(authHeader);
        if (userRole == 1) return new SubscriptionStatusResponse(-1, -1);
        SubscribeStatus status = subscribeStatusRepo.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("No subscription record"));
        return new SubscriptionStatusResponse(status.getValidity(), status.getCount());
    }
}

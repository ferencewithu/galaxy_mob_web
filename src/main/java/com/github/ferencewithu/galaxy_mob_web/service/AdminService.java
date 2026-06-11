package com.github.ferencewithu.galaxy_mob_web.service;

import com.github.ferencewithu.galaxy_mob_web.dao.*;
import com.github.ferencewithu.galaxy_mob_web.dto.*;
import com.github.ferencewithu.galaxy_mob_web.entity.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final PaymentOrderRepository paymentOrderRepo;
    private final TeacherApplicationRepository teacherApplicationRepo;
    private final AccountRepository accountRepo;
    private final TeacherRepository teacherRepo;
    private final CourseRepository courseRepo;
    private final SubscribeStatusRepository subscribeStatusRepo;
    private final AuthService authService;

    public AdminService(PaymentOrderRepository paymentOrderRepo,
                        TeacherApplicationRepository teacherApplicationRepo,
                        AccountRepository accountRepo, TeacherRepository teacherRepo,
                        CourseRepository courseRepo, SubscribeStatusRepository subscribeStatusRepo,
                        AuthService authService) {
        this.paymentOrderRepo = paymentOrderRepo;
        this.teacherApplicationRepo = teacherApplicationRepo;
        this.accountRepo = accountRepo;
        this.teacherRepo = teacherRepo;
        this.courseRepo = courseRepo;
        this.subscribeStatusRepo = subscribeStatusRepo;
        this.authService = authService;
    }

    public RevenueResponse getRevenue(String authHeader) {
        requireAdmin(authHeader);

        List<PaymentOrder> paid = paymentOrderRepo.findByPayStatus(1);
        long total = paid.stream().mapToLong(o -> o.getAmount().longValue()).sum();

        LocalDate today = LocalDate.now();
        long todayTotal = paid.stream()
                .filter(o -> o.getTime().toLocalDate().equals(today))
                .mapToLong(o -> o.getAmount().longValue()).sum();

        // anomaly filter: exclude orders whose amount > 3 * average
        long cleanTotal = total;
        long cleanToday = todayTotal;
        if (!paid.isEmpty()) {
            double avg = paid.stream().mapToLong(o -> o.getAmount().longValue()).average().orElse(0);
            double threshold = avg * 3;
            cleanTotal = paid.stream()
                    .filter(o -> o.getAmount().doubleValue() <= threshold)
                    .mapToLong(o -> o.getAmount().longValue()).sum();
            cleanToday = paid.stream()
                    .filter(o -> o.getTime().toLocalDate().equals(today))
                    .filter(o -> o.getAmount().doubleValue() <= threshold)
                    .mapToLong(o -> o.getAmount().longValue()).sum();
        }

        return new RevenueResponse(total, cleanTotal, todayTotal, cleanToday);
    }

    public List<TeacherApplicationItem> getTeacherApplications(String authHeader) {
        requireAdmin(authHeader);
        List<TeacherApplication> apps = teacherApplicationRepo.findByStatus(0);
        List<Long> userIds = apps.stream().map(TeacherApplication::getUserId).collect(Collectors.toList());
        Map<Long, Account> accountMap = accountRepo.findAllById(userIds).stream()
                .collect(Collectors.toMap(Account::getUserId, a -> a));
        return apps.stream().map(app -> {
            Account acc = accountMap.get(app.getUserId());
            return new TeacherApplicationItem(app.getUserId(), acc.getUserNo(), acc.getUserName(), app.getSubject(), app.getDescription());
        }).collect(Collectors.toList());
    }

    @Transactional
    public void reviewApplication(String authHeader, ReviewApplicationRequest req) {
        requireAdmin(authHeader);
        TeacherApplication app = teacherApplicationRepo.findByUserId(req.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        if (Boolean.TRUE.equals(req.getApprove())) {
            teacherRepo.save(new Teacher(null, req.getUserId(), app.getSubject(), app.getDescription()));
            accountRepo.findByUserId(req.getUserId()).ifPresent(acc -> {
                acc.setUserRole(1);
                accountRepo.save(acc);
            });
            // teacher subscription: validity=-1, count=-1 (unlimited)
            SubscribeStatus status = subscribeStatusRepo.findByUserId(req.getUserId())
                    .orElse(new SubscribeStatus(req.getUserId(), -1, -1));
            status.setValidity(-1);
            status.setCount(-1);
            subscribeStatusRepo.save(status);
            app.setStatus(1);
        } else {
            app.setStatus(2);
        }
        teacherApplicationRepo.save(app);
    }

    public List<TeacherItem> getTeachers(String authHeader) {
        requireAdmin(authHeader);
        List<Teacher> teachers = teacherRepo.findAll();
        List<Long> userIds = teachers.stream().map(Teacher::getUserId).collect(Collectors.toList());
        Map<Long, Account> accountMap = accountRepo.findAllById(userIds).stream()
                .collect(Collectors.toMap(Account::getUserId, a -> a));
        return teachers.stream().map(t -> new TeacherItem(
                t.getId(),
                accountMap.get(t.getUserId()).getUserName(),
                t.getSubject()
        )).collect(Collectors.toList());
    }

    public AddCourseResponse addCourse(String authHeader, AddCourseRequest req) {
        requireAdmin(authHeader);
        LocalDate date = LocalDate.parse(req.getDate());
        System.out.println(req.getTime());
        System.out.println(req.getLocation());
        System.out.println(req.getSubject());
        System.out.println(req.getTeacherId());
        System.out.println(req.getCapacity());
        Course course = new Course(null, date, req.getTime(), req.getLocation(),
                req.getSubject(), req.getTeacherId(), req.getCapacity());
        course = courseRepo.save(course);
        return new AddCourseResponse(course.getCourseId());
    }

    private void requireAdmin(String authHeader) {
        if (authService.resolveUserRole(authHeader) != 2) {
            throw new IllegalArgumentException("Admin access required");
        }
    }
}

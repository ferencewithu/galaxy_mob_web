package com.github.ferencewithu.galaxy_mob_web.controller;

import com.github.ferencewithu.galaxy_mob_web.dto.*;
import com.github.ferencewithu.galaxy_mob_web.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // GET /api/admin/revenue
    @GetMapping("/revenue")
    public ResponseEntity<RevenueResponse> getRevenue(
            @RequestHeader("Authorization") String authorization) {
        return ResponseEntity.ok(adminService.getRevenue(authorization));
    }

    // GET /api/admin/teacher-applications
    @GetMapping("/teacher-applications")
    public ResponseEntity<List<TeacherApplicationItem>> getTeacherApplications(
            @RequestHeader("Authorization") String authorization) {
        return ResponseEntity.ok(adminService.getTeacherApplications(authorization));
    }

    // POST /api/admin/teacher-applications/review
    @PostMapping("/teacher-applications/review")
    public ResponseEntity<Void> reviewTeacherApplication(
            @RequestHeader("Authorization") String authorization,
            @RequestBody ReviewApplicationRequest request) {
        adminService.reviewApplication(authorization, request);
        return ResponseEntity.ok().build();
    }

    // GET /api/admin/teachers
    @GetMapping("/teachers")
    public ResponseEntity<List<TeacherItem>> getTeachers(
            @RequestHeader("Authorization") String authorization) {
        return ResponseEntity.ok(adminService.getTeachers(authorization));
    }

    // POST /api/admin/courses
    @PostMapping("/courses")
    public ResponseEntity<AddCourseResponse> addCourse(
            @RequestHeader("Authorization") String authorization,
            @RequestBody AddCourseRequest request) {
        return ResponseEntity.ok(adminService.addCourse(authorization, request));
    }
}

package com.github.ferencewithu.galaxy_mob_web.controller;

import com.github.ferencewithu.galaxy_mob_web.dto.*;
import com.github.ferencewithu.galaxy_mob_web.service.CourseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // GET /api/courses/week?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD
    @GetMapping("/courses/week")
    public ResponseEntity<Map<String, Map<Integer, List<CourseDto>>>> getWeekCourses(
            @RequestHeader("Authorization") String authorization,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(courseService.getWeekCourses(authorization, startDate, endDate));
    }

    // GET /api/bookings/mine
    @GetMapping("/bookings/mine")
    public ResponseEntity<List<CourseDto>> getMyBookings(
            @RequestHeader("Authorization") String authorization) {
        return ResponseEntity.ok(courseService.getMyBookings(authorization));
    }

    // POST /api/bookings
    @PostMapping("/bookings")
    public ResponseEntity<Void> createBooking(
            @RequestHeader("Authorization") String authorization,
            @RequestBody BookingRequest request) {
        courseService.createBooking(authorization, request);
        return ResponseEntity.ok().build();
    }

    // DELETE /api/bookings
    @DeleteMapping("/bookings")
    public ResponseEntity<Void> cancelBooking(
            @RequestHeader("Authorization") String authorization,
            @RequestBody BookingRequest request) {
        courseService.cancelBooking(authorization, request);
        return ResponseEntity.ok().build();
    }

    // GET /api/subscriptions/status
    @GetMapping("/subscriptions/status")
    public ResponseEntity<SubscriptionStatusResponse> getSubscriptionStatus(
            @RequestHeader("Authorization") String authorization) {
        return ResponseEntity.ok(courseService.getSubscriptionStatus(authorization));
    }
}

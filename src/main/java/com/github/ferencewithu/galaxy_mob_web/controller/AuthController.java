package com.github.ferencewithu.galaxy_mob_web.controller;

import com.github.ferencewithu.galaxy_mob_web.dto.*;
import com.github.ferencewithu.galaxy_mob_web.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/login
    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // PUT /api/user/profile
    @PutMapping("/user/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @RequestHeader("Authorization") String authorization,
            @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(authService.updateProfile(authorization, request));
    }

    // POST /api/teacher-applications
    @PostMapping("/teacher-applications")
    public ResponseEntity<Void> applyForTeacher(
            @RequestHeader("Authorization") String authorization,
            @RequestBody com.github.ferencewithu.galaxy_mob_web.dto.ApplyForTeacherRequest request) {
        authService.applyForTeacher(authorization, request);
        return ResponseEntity.ok().build();
    }
}

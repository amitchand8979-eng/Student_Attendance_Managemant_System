package com.attendance.controller;

import com.attendance.dto.JwtResponse;
import com.attendance.dto.LoginRequest;
import com.attendance.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/student/login")
    public ResponseEntity<JwtResponse> studentLogin(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.loginStudent(request));
    }

    @PostMapping("/teacher/login")
    public ResponseEntity<JwtResponse> teacherLogin(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.loginTeacher(request));
    }
}


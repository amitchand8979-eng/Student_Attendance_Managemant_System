package com.attendance.controller;

import com.attendance.dto.CreateStudentRequest;
import com.attendance.dto.CreateTeacherRequest;
import com.attendance.dto.TeacherAssignRequest;
import com.attendance.entity.Student;
import com.attendance.entity.Teacher;
import com.attendance.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {
    private final AdminService adminService;
    private final String seedToken;

    public AdminController(AdminService adminService, @Value("${app.admin.seed.token:changeme}") String seedToken) {
        this.adminService = adminService;
        this.seedToken = seedToken;
    }

    private void checkToken(String header) {
        if (header == null || !header.equals(seedToken)) {
            throw new RuntimeException("Unauthorized");
        }
    }

    @PostMapping("/seed-demo")
    public ResponseEntity<Void> seedDemo(@RequestHeader(name = "X-Seed-Token", required = false) String token) {
        checkToken(token);
        adminService.seedDemo();
        return ResponseEntity.status(HttpStatus.CREATED).build();
        }

    @PostMapping("/student")
    public ResponseEntity<Student> createStudent(@RequestHeader(name = "X-Seed-Token", required = false) String token,
                                                 @Valid @RequestBody CreateStudentRequest req) {
        checkToken(token);
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createStudent(req));
    }

    @PostMapping("/teacher")
    public ResponseEntity<Teacher> createTeacher(@RequestHeader(name = "X-Seed-Token", required = false) String token,
                                                 @Valid @RequestBody CreateTeacherRequest req) {
        checkToken(token);
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createTeacher(req));
    }

    @PostMapping("/assign")
    public ResponseEntity<Void> assign(@RequestHeader(name = "X-Seed-Token", required = false) String token,
                                       @Valid @RequestBody TeacherAssignRequest req) {
        checkToken(token);
        adminService.assignSubject(req.getTeacherId(), req.getSubjectCode());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}


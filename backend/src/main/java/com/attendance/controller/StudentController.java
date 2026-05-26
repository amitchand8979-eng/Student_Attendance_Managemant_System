package com.attendance.controller;

import com.attendance.dto.StudentAttendanceSummary;
import com.attendance.entity.Student;
import com.attendance.service.StudentService;
import com.attendance.service.SubjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@CrossOrigin
public class StudentController {
    private final StudentService studentService;
    private final SubjectService subjectService;

    public StudentController(StudentService studentService, SubjectService subjectService) {
        this.studentService = studentService;
        this.subjectService = subjectService;
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> profile(Authentication authentication) {
        String studentId = authentication.getName();
        Student s = studentService.getByStudentId(studentId);
        Map<String, Object> res = new HashMap<>();
        res.put("name", s.getName());
        res.put("studentId", s.getStudentId());
        res.put("subjects", subjectService.getAll());
        return ResponseEntity.ok(res);
    }
}


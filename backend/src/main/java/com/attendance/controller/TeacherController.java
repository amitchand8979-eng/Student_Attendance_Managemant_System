package com.attendance.controller;

import com.attendance.dto.TeacherAssignRequest;
import com.attendance.entity.Student;
import com.attendance.entity.Teacher;
import com.attendance.entity.TeacherSubject;
import com.attendance.service.StudentService;
import com.attendance.service.TeacherService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@CrossOrigin
public class TeacherController {
    private final TeacherService teacherService;
    private final StudentService studentService;

    public TeacherController(TeacherService teacherService, StudentService studentService) {
        this.teacherService = teacherService;
        this.studentService = studentService;
    }

    @GetMapping("/me/assignments")
    public ResponseEntity<List<TeacherSubject>> myAssignments(Authentication authentication) {
        String teacherId = authentication.getName();
        Teacher teacher = teacherService.getByTeacherId(teacherId);
        return ResponseEntity.ok(teacherService.getAssignments(teacher));
    }

    @PostMapping("/assign")
    public ResponseEntity<TeacherSubject> assign(@Valid @RequestBody TeacherAssignRequest request) {
        return ResponseEntity.ok(teacherService.assignSubject(request.getTeacherId(), request.getSubjectCode()));
    }

    @GetMapping("/students")
    public ResponseEntity<List<Student>> listStudents() {
        return ResponseEntity.ok(studentService.getAll());
    }
}


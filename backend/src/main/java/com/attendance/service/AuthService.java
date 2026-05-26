package com.attendance.service;

import com.attendance.dto.JwtResponse;
import com.attendance.dto.LoginRequest;
import com.attendance.entity.Student;
import com.attendance.entity.Teacher;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.TeacherRepository;
import com.attendance.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(StudentRepository studentRepository, TeacherRepository teacherRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public JwtResponse loginStudent(LoginRequest request) {
        Student student = studentRepository.findByStudentId(request.getUserId()).orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "STUDENT");
        String token = jwtUtil.generateToken(claims, student.getStudentId());
        return JwtResponse.builder().token(token).role("STUDENT").name(student.getName()).userId(student.getStudentId()).build();
    }

    public JwtResponse loginTeacher(LoginRequest request) {
        Teacher teacher = teacherRepository.findByTeacherId(request.getUserId()).orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!passwordEncoder.matches(request.getPassword(), teacher.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "TEACHER");
        String token = jwtUtil.generateToken(claims, teacher.getTeacherId());
        return JwtResponse.builder().token(token).role("TEACHER").name(teacher.getName()).userId(teacher.getTeacherId()).build();
    }
}


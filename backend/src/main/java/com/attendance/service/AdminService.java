package com.attendance.service;

import com.attendance.dto.CreateStudentRequest;
import com.attendance.dto.CreateTeacherRequest;
import com.attendance.entity.Student;
import com.attendance.entity.Teacher;
import com.attendance.repository.StudentRepository;
import com.attendance.repository.TeacherRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;
    private final TeacherService teacherService;

    public AdminService(StudentRepository studentRepository, TeacherRepository teacherRepository, PasswordEncoder passwordEncoder, TeacherService teacherService) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
        this.teacherService = teacherService;
    }

    public Student createStudent(CreateStudentRequest req) {
        if (studentRepository.existsByStudentId(req.getStudentId())) {
            return studentRepository.findByStudentId(req.getStudentId()).get();
        }
        Student s = Student.builder()
                .name(req.getName())
                .studentId(req.getStudentId())
                .password(passwordEncoder.encode(req.getPassword()))
                .build();
        return studentRepository.save(s);
    }

    public Teacher createTeacher(CreateTeacherRequest req) {
        if (teacherRepository.existsByTeacherId(req.getTeacherId())) {
            return teacherRepository.findByTeacherId(req.getTeacherId()).get();
        }
        Teacher t = Teacher.builder()
                .name(req.getName())
                .teacherId(req.getTeacherId())
                .password(passwordEncoder.encode(req.getPassword()))
                .build();
        return teacherRepository.save(t);
    }

    public void assignSubject(String teacherId, String subjectCode) {
        teacherService.assignSubject(teacherId, subjectCode);
    }

    public void seedDemo() {
        // Teachers
        createTeacher(new CreateTeacherRequest("Dr. Smith", "T2001", "password"));
        createTeacher(new CreateTeacherRequest("Prof. Johnson", "T2002", "password"));
        createTeacher(new CreateTeacherRequest("Dr. Brown", "T2003", "password"));

        // Students
        createStudent(new CreateStudentRequest("Alice", "S1001", "password"));
        createStudent(new CreateStudentRequest("Bob", "S1002", "password"));
        createStudent(new CreateStudentRequest("Charlie", "S1003", "password"));
        createStudent(new CreateStudentRequest("David", "S1004", "password"));
        createStudent(new CreateStudentRequest("Eve", "S1005", "password"));

        // Assignments
        assignSubject("T2001", "TCS-401"); // Dr. Smith -> Core
        assignSubject("T2001", "TCS-402");
        assignSubject("T2002", "TCS-421"); // Prof. Johnson -> Elective
        assignSubject("T2002", "TCS-451");
        assignSubject("T2003", "PCS-403"); // Dr. Brown -> Lab
        assignSubject("T2003", "PCS-408");
    }
}


package com.attendance.service;

import com.attendance.entity.Subject;
import com.attendance.entity.Teacher;
import com.attendance.entity.TeacherSubject;
import com.attendance.repository.SubjectRepository;
import com.attendance.repository.TeacherRepository;
import com.attendance.repository.TeacherSubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherService {
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;

    public TeacherService(TeacherRepository teacherRepository, SubjectRepository subjectRepository, TeacherSubjectRepository teacherSubjectRepository) {
        this.teacherRepository = teacherRepository;
        this.subjectRepository = subjectRepository;
        this.teacherSubjectRepository = teacherSubjectRepository;
    }

    public Teacher getByTeacherId(String teacherId) {
        return teacherRepository.findByTeacherId(teacherId).orElseThrow(() -> new RuntimeException("Teacher not found"));
    }

    public List<TeacherSubject> getAssignments(Teacher teacher) {
        return teacherSubjectRepository.findByTeacher(teacher);
    }

    public TeacherSubject assignSubject(String teacherId, String subjectCode) {
        Teacher teacher = getByTeacherId(teacherId);
        Subject subject = subjectRepository.findBySubjectCode(subjectCode).orElseThrow(() -> new RuntimeException("Subject not found"));
        if (teacherSubjectRepository.existsByTeacherAndSubject(teacher, subject)) {
            return teacherSubjectRepository.findByTeacherAndSubject(teacher, subject).get();
        }
        TeacherSubject ts = TeacherSubject.builder().teacher(teacher).subject(subject).build();
        return teacherSubjectRepository.save(ts);
    }
}


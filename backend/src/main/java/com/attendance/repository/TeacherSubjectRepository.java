package com.attendance.repository;

import com.attendance.entity.Subject;
import com.attendance.entity.Teacher;
import com.attendance.entity.TeacherSubject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherSubjectRepository extends JpaRepository<TeacherSubject, Long> {
    List<TeacherSubject> findByTeacher(Teacher teacher);
    Optional<TeacherSubject> findByTeacherAndSubject(Teacher teacher, Subject subject);
    boolean existsByTeacherAndSubject(Teacher teacher, Subject subject);
}


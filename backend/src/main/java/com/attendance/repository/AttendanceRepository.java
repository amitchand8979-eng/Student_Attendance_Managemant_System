package com.attendance.repository;

import com.attendance.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByStudentAndSubjectAndDate(Student student, Subject subject, LocalDate date);
    List<Attendance> findByStudentAndSubjectAndDateBetween(Student student, Subject subject, LocalDate start, LocalDate end);
    List<Attendance> findByStudentAndDateBetween(Student student, LocalDate start, LocalDate end);
    List<Attendance> findBySubjectAndDate(Subject subject, LocalDate date);
    List<Attendance> findBySubjectAndDateBetween(Subject subject, LocalDate start, LocalDate end);
    List<Attendance> findByStudent(Student student);
    List<Attendance> findByStudentAndSubject(Student student, Subject subject);

    @Query("select count(a) from Attendance a where a.student = :student and a.subject = :subject and a.status = 'PRESENT'")
    long countPresentByStudentAndSubject(@Param("student") Student student, @Param("subject") Subject subject);

    @Query("select count(a) from Attendance a where a.student = :student and a.subject = :subject")
    long countTotalByStudentAndSubject(@Param("student") Student student, @Param("subject") Subject subject);
}


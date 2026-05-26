package com.attendance.service;

import com.attendance.dto.StudentAttendanceSummary;
import com.attendance.entity.*;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.TeacherSubjectRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final StudentService studentService;
    private final SubjectService subjectService;
    private final TeacherService teacherService;
    private final TeacherSubjectRepository teacherSubjectRepository;

    public AttendanceService(AttendanceRepository attendanceRepository, StudentService studentService, SubjectService subjectService, TeacherService teacherService, TeacherSubjectRepository teacherSubjectRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentService = studentService;
        this.subjectService = subjectService;
        this.teacherService = teacherService;
        this.teacherSubjectRepository = teacherSubjectRepository;
    }

    public Attendance markAttendance(String teacherId, String studentId, String subjectCode, LocalDate date, AttendanceStatus status) {
        Teacher teacher = teacherService.getByTeacherId(teacherId);
        Subject subject = subjectService.getByCode(subjectCode);
        if (!teacherSubjectRepository.existsByTeacherAndSubject(teacher, subject)) {
            throw new RuntimeException("Unauthorized for subject");
        }
        Student student = studentService.getByStudentId(studentId);
        Optional<Attendance> existing = attendanceRepository.findByStudentAndSubjectAndDate(student, subject, date);
        if (existing.isPresent()) {
            throw new RuntimeException("Attendance already marked");
        }
        Attendance a = Attendance.builder().student(student).subject(subject).date(date).status(status).build();
        return attendanceRepository.save(a);
    }

    public Attendance updateAttendance(String teacherId, String studentId, String subjectCode, LocalDate date, AttendanceStatus status) {
        Teacher teacher = teacherService.getByTeacherId(teacherId);
        Subject subject = subjectService.getByCode(subjectCode);
        if (!teacherSubjectRepository.existsByTeacherAndSubject(teacher, subject)) {
            throw new RuntimeException("Unauthorized for subject");
        }
        Student student = studentService.getByStudentId(studentId);
        Attendance a = attendanceRepository.findByStudentAndSubjectAndDate(student, subject, date).orElseThrow(() -> new RuntimeException("Attendance not found"));
        a.setStatus(status);
        return attendanceRepository.save(a);
    }

    public List<Attendance> getAttendanceByDateForSubject(String subjectCode, LocalDate date) {
        Subject subject = subjectService.getByCode(subjectCode);
        return attendanceRepository.findBySubjectAndDate(subject, date);
    }

    public List<Attendance> getAttendanceForSubjectBetween(String subjectCode, LocalDate start, LocalDate end) {
        Subject subject = subjectService.getByCode(subjectCode);
        return attendanceRepository.findBySubjectAndDateBetween(subject, start, end);
    }

    public Map<String, Object> getMonthlyReportForSubject(String subjectCode, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<Attendance> list = getAttendanceForSubjectBetween(subjectCode, start, end);
        Map<String, Map<String, String>> table = new HashMap<>();
        for (Attendance a : list) {
            String sid = a.getStudent().getStudentId();
            String dateKey = a.getDate().toString();
            table.computeIfAbsent(sid, k -> new HashMap<>()).put(dateKey, a.getStatus().name());
        }
        Map<String, Object> res = new HashMap<>();
        res.put("start", start.toString());
        res.put("end", end.toString());
        res.put("data", table);
        return res;
    }

    public List<StudentAttendanceSummary> getStudentSummary(String studentId) {
        Student student = studentService.getByStudentId(studentId);
        List<Attendance> records = attendanceRepository.findByStudent(student).stream().collect(Collectors.toList());
        Map<Subject, List<Attendance>> group = records.stream().collect(Collectors.groupingBy(Attendance::getSubject));
        List<StudentAttendanceSummary> summaries = new ArrayList<>();
        for (Map.Entry<Subject, List<Attendance>> e : group.entrySet()) {
            Subject subject = e.getKey();
            long total = e.getValue().size();
            long present = e.getValue().stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
            double percentage = total == 0 ? 0.0 : (present * 100.0 / total);
            summaries.add(StudentAttendanceSummary.builder()
                    .subjectCode(subject.getSubjectCode())
                    .subjectName(subject.getSubjectName())
                    .presentCount(present)
                    .totalCount(total)
                    .percentage(percentage)
                    .build());
        }
        return summaries;
    }

    public List<Attendance> getStudentMonthly(String studentId, Integer year, Integer month, String subjectCode) {
        Student student = studentService.getByStudentId(studentId);
        LocalDate start;
        LocalDate end;
        if (year != null && month != null) {
            YearMonth ym = YearMonth.of(year, month);
            start = ym.atDay(1);
            end = ym.atEndOfMonth();
        } else {
            start = LocalDate.now().withDayOfMonth(1);
            end = LocalDate.now();
        }
        if (subjectCode != null && !subjectCode.isBlank()) {
            Subject subject = subjectService.getByCode(subjectCode);
            return attendanceRepository.findByStudentAndSubjectAndDateBetween(student, subject, start, end);
        }
        return attendanceRepository.findByStudentAndDateBetween(student, start, end);
    }
}


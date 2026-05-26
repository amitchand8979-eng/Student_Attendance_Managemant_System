package com.attendance.controller;

import com.attendance.dto.AttendanceMarkRequest;
import com.attendance.dto.AttendanceUpdateRequest;
import com.attendance.dto.DateRangeRequest;
import com.attendance.dto.StudentAttendanceSummary;
import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceStatus;
import com.attendance.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
public class AttendanceController {
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/api/teacher/attendance/mark")
    public ResponseEntity<Attendance> mark(Authentication authentication, @Valid @RequestBody AttendanceMarkRequest request) {
        String teacherId = authentication.getName();
        Attendance a = attendanceService.markAttendance(
                teacherId,
                request.getStudentId(),
                request.getSubjectCode(),
                LocalDate.parse(request.getDate()),
                AttendanceStatus.valueOf(request.getStatus().toUpperCase())
        );
        return ResponseEntity.ok(a);
    }

    @PutMapping("/api/teacher/attendance/update")
    public ResponseEntity<Attendance> update(Authentication authentication, @Valid @RequestBody AttendanceUpdateRequest request) {
        String teacherId = authentication.getName();
        Attendance a = attendanceService.updateAttendance(
                teacherId,
                request.getStudentId(),
                request.getSubjectCode(),
                LocalDate.parse(request.getDate()),
                AttendanceStatus.valueOf(request.getStatus().toUpperCase())
        );
        return ResponseEntity.ok(a);
    }

    @GetMapping("/api/teacher/attendance/by-date")
    public ResponseEntity<List<Attendance>> byDate(@RequestParam String subjectCode, @RequestParam String date) {
        return ResponseEntity.ok(attendanceService.getAttendanceByDateForSubject(subjectCode, LocalDate.parse(date)));
    }

    @GetMapping("/api/teacher/attendance/monthly")
    public ResponseEntity<Map<String, Object>> monthly(@RequestParam String subjectCode, @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(attendanceService.getMonthlyReportForSubject(subjectCode, year, month));
    }

    @GetMapping(value = "/api/teacher/attendance/export", produces = "text/csv")
    public ResponseEntity<String> exportCsv(@RequestParam String subjectCode, @RequestParam int year, @RequestParam int month) {
        Map<String, Object> report = attendanceService.getMonthlyReportForSubject(subjectCode, year, month);
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<String> dates = start.datesUntil(end.plusDays(1)).map(LocalDate::toString).toList();
        StringBuilder sb = new StringBuilder();
        sb.append("Student ID");
        for (String d : dates) sb.append(",").append(d);
        sb.append("\n");
        Map<String, Map<String, String>> data = (Map<String, Map<String, String>>) report.get("data");
        for (Map.Entry<String, Map<String, String>> e : data.entrySet()) {
            sb.append(e.getKey());
            for (String d : dates) {
                String v = e.getValue().getOrDefault(d, "");
                sb.append(",").append(v);
            }
            sb.append("\n");
        }
        return ResponseEntity.ok(sb.toString());
    }

    @GetMapping("/api/student/attendance/summary")
    public ResponseEntity<List<StudentAttendanceSummary>> summary(Authentication authentication) {
        String studentId = authentication.getName();
        return ResponseEntity.ok(attendanceService.getStudentSummary(studentId));
    }

    @GetMapping("/api/student/attendance/monthly")
    public ResponseEntity<List<Attendance>> studentMonthly(Authentication authentication,
                                                          @RequestParam(required = false) Integer year,
                                                          @RequestParam(required = false) Integer month,
                                                          @RequestParam(required = false) String subjectCode) {
        String studentId = authentication.getName();
        return ResponseEntity.ok(attendanceService.getStudentMonthly(studentId, year, month, subjectCode));
    }
}

package com.attendance.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StudentAttendanceSummary {
    private String subjectCode;
    private String subjectName;
    private long presentCount;
    private long totalCount;
    private double percentage;
}


package com.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AttendanceUpdateRequest {
    @NotBlank
    private String studentId;
    @NotBlank
    private String subjectCode;
    @NotBlank
    private String date;
    @NotBlank
    private String status;
}


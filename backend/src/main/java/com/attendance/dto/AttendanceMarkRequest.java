package com.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AttendanceMarkRequest {
    @NotBlank
    private String studentId;
    @NotBlank
    private String subjectCode;
    @NotBlank
    private String date;
    @NotBlank
    private String status;
}


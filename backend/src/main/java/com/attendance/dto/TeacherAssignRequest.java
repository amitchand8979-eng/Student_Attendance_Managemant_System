package com.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeacherAssignRequest {
    @NotBlank
    private String teacherId;
    @NotBlank
    private String subjectCode;
}


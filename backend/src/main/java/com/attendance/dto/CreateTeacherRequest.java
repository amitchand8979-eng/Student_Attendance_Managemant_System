package com.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTeacherRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String teacherId;
    @NotBlank
    private String password;
}


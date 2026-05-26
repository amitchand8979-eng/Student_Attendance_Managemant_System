package com.attendance.dto;

import lombok.Data;

@Data
public class DateRangeRequest {
    private String startDate;
    private String endDate;
    private Integer month;
    private Integer year;
    private String subjectCode;
}


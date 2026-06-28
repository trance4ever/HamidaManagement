package com.qsl.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AttendanceRecord {
    private Integer recordId;
    private String employeeNo;
    private String employeeName;
    private LocalDateTime punchTime;
}

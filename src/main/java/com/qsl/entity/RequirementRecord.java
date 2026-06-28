package com.qsl.entity;

import lombok.Data;

@Data
public class RequirementRecord {
    private Long recordId;
    private String employeeNo;
    private String description;
    private Integer status;
}

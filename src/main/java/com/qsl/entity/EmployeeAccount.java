package com.qsl.entity;

import lombok.Data;

@Data
public class EmployeeAccount {
    private Long recordId;
    private String employeeNo;
    private String password;
    private Integer permissionType;
}

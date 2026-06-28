package com.qsl.entity;

import lombok.Data;

@Data
public class PersonnelDetail {
    private Integer recordId;
    private String employeeNo;
    private String employeeName;
    private String mentorNo;
    private Integer status;
    private String remark;
    private String phone;
}

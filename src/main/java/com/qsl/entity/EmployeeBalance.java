package com.qsl.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EmployeeBalance {
    private String employeeNo;
    private BigDecimal localBalance;
    private BigDecimal cnyBalance;
}

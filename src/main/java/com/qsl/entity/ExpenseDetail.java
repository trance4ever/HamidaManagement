package com.qsl.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExpenseDetail {
    private Long recordId;
    private String employeeNo;
    private LocalDateTime expenseTime;
    private String expenseDesc;
    private Integer currencyType;
    private BigDecimal amount;
    private Integer expenseType;
}

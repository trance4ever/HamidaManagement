package com.qsl.mapper;

import com.qsl.entity.EmployeeBalance;

import java.util.List;

public interface EmployeeBalanceMapper {
    int insert(EmployeeBalance entity);

    EmployeeBalance selectById(String employeeNo);

    List<EmployeeBalance> selectAll();

    int updateById(EmployeeBalance entity);

    int deleteById(String employeeNo);
}

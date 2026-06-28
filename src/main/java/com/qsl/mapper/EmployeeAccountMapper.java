package com.qsl.mapper;

import com.qsl.entity.EmployeeAccount;

import java.util.List;

public interface EmployeeAccountMapper {
    int insert(EmployeeAccount entity);

    EmployeeAccount selectById(Long recordId);

    EmployeeAccount selectByEmployeeNo(String employeeNo);

    List<EmployeeAccount> selectAll();

    int updateById(EmployeeAccount entity);

    int deleteById(Long recordId);
}

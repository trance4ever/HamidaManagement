package com.qsl.controller;

import com.qsl.common.JwtUtil;
import com.qsl.common.Result;
import com.qsl.entity.EmployeeAccount;
import com.qsl.mapper.EmployeeAccountMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/personnel")
public class PersonnelController {

    private final EmployeeAccountMapper employeeAccountMapper;
    private final JwtUtil jwtUtil;

    public PersonnelController(EmployeeAccountMapper employeeAccountMapper, JwtUtil jwtUtil) {
        this.employeeAccountMapper = employeeAccountMapper;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/login")
    public Result<String> login(@RequestParam("employee_no") String employeeNo,
                                @RequestParam("password") String password) {
        if (employeeNo == null || employeeNo.length() != 8) {
            return new Result<>(6001, "账号错误", null);
        }
        if (password == null || password.length() > 100) {
            return new Result<>(6002, "密码错误", null);
        }

        EmployeeAccount account = employeeAccountMapper.selectByEmployeeNo(employeeNo);
        if (account == null) {
            return new Result<>(6001, "账号错误", null);
        }
        if (!password.equals(account.getPassword())) {
            return new Result<>(6002, "密码错误", null);
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("employeeNo", account.getEmployeeNo());
        claims.put("permissionType", account.getPermissionType());
        claims.put("recordId", account.getRecordId());

        String token = jwtUtil.createToken(claims);
        return new Result<>(0, "success", token);
    }
}

package com.qsl.controller;

import com.qsl.common.JwtUtil;
import com.qsl.common.Result;
import com.qsl.dto.VehicleStatusInsertRequest;
import com.qsl.dto.VehicleStatusRecordView;
import com.qsl.entity.VehicleInfo;
import com.qsl.entity.VehicleStatusRecord;
import com.qsl.mapper.VehicleInfoMapper;
import com.qsl.mapper.VehicleStatusRecordMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/vehiclestatus")
public class VehicleStatusController {

    private final VehicleStatusRecordMapper vehicleStatusRecordMapper;
    private final VehicleInfoMapper vehicleInfoMapper;
    private final JwtUtil jwtUtil;

    public VehicleStatusController(VehicleStatusRecordMapper vehicleStatusRecordMapper,
                                   VehicleInfoMapper vehicleInfoMapper,
                                   JwtUtil jwtUtil) {
        this.vehicleStatusRecordMapper = vehicleStatusRecordMapper;
        this.vehicleInfoMapper = vehicleInfoMapper;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/list")
    public Result<List<VehicleStatusRecordView>> list(@RequestParam("vehicle_id") Integer vehicleId,
                                                      @RequestParam(value = "token", required = false) String tokenParam,
                                                      @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (vehicleId == null) {
            return new Result<>(2002, "数据类型错误", null);
        }

        VehicleInfo vehicleInfo = vehicleInfoMapper.selectById(vehicleId);
        if (vehicleInfo == null) {
            return new Result<>(2004, "vehicle_id不存在", null);
        }

        List<VehicleStatusRecord> records = vehicleStatusRecordMapper.selectByVehicleId(vehicleId);
        List<VehicleStatusRecordView> payload = new ArrayList<>();
        for (VehicleStatusRecord record : records) {
            payload.add(new VehicleStatusRecordView(record.getRecordTime(), record.getStatusCode(), record.getRemark()));
        }
        return new Result<>(0, "success", payload);
    }

    @PostMapping("/insert")
    public Result<Void> insert(@RequestBody VehicleStatusInsertRequest request,
                               @RequestParam(value = "token", required = false) String tokenParam,
                               @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (!isInsertRequestValid(request)) {
            return new Result<>(2005, "数据格式不对", null);
        }

        VehicleInfo vehicleInfo = vehicleInfoMapper.selectById(request.getVehicleId());
        if (vehicleInfo == null) {
            return new Result<>(2004, "vehicle_id不存在", null);
        }

        VehicleStatusRecord statusRecord = new VehicleStatusRecord();
        statusRecord.setVehicleId(request.getVehicleId());
        statusRecord.setRecordTime(null);
        statusRecord.setStatusCode(request.getStatusCode());
        statusRecord.setRemark(request.getRemark());
        try {
            int rows = vehicleStatusRecordMapper.insert(statusRecord);
            if (rows > 0) {
                return new Result<>(0, "success", null);
            }
            return new Result<>(2005, "数据格式不对", null);
        } catch (DataAccessException e) {
            return new Result<>(2005, "数据格式不对", null);
        }
    }

    @PostMapping("/delete")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(@RequestBody List<Long> recordIds,
                               @RequestParam(value = "token", required = false) String tokenParam,
                               @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (recordIds == null || recordIds.isEmpty() || recordIds.stream().anyMatch(id -> id == null)) {
            return new Result<>(2005, "数据格式不对", null);
        }

        Set<Long> uniqueSet = new LinkedHashSet<>(recordIds);
        List<Long> uniqueIds = new ArrayList<>(uniqueSet);

        Long existsCount = vehicleStatusRecordMapper.countByRecordIds(uniqueIds);
        if (existsCount == null || existsCount != uniqueIds.size()) {
            return new Result<>(2006, "record_id不存在", null);
        }

        int deleted = vehicleStatusRecordMapper.deleteByRecordIds(uniqueIds);
        if (deleted != uniqueIds.size()) {
            return new Result<>(2006, "record_id不存在", null);
        }
        return new Result<>(0, "success", null);
    }

    private String extractToken(String tokenParam, String authorizationHeader) {
        if (tokenParam != null && !tokenParam.isBlank()) {
            return tokenParam.trim();
        }
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return null;
        }
        String prefix = "Bearer ";
        if (authorizationHeader.startsWith(prefix)) {
            return authorizationHeader.substring(prefix.length()).trim();
        }
        return authorizationHeader.trim();
    }

    private boolean isInsertRequestValid(VehicleStatusInsertRequest request) {
        return request != null
                && request.getVehicleId() != null
                && request.getStatusCode() != null
                && request.getRemark() != null
                && !request.getRemark().isBlank();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleJsonTypeError() {
        return new Result<>(2005, "数据格式不对", null);
    }
}

package com.qsl.controller;

import com.qsl.common.JwtUtil;
import com.qsl.common.Result;
import com.qsl.dto.VehicleInfoModifyRequest;
import com.qsl.entity.VehicleInfo;
import com.qsl.entity.VehicleStatusRecord;
import com.qsl.mapper.VehicleInfoMapper;
import com.qsl.mapper.VehicleStatusRecordMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/vehicleinfo")
public class VehicleInfoController {

    private static final int PAGE_SIZE = 10;

    private final VehicleInfoMapper vehicleInfoMapper;
    private final VehicleStatusRecordMapper vehicleStatusRecordMapper;
    private final JwtUtil jwtUtil;

    public VehicleInfoController(VehicleInfoMapper vehicleInfoMapper,
                                 VehicleStatusRecordMapper vehicleStatusRecordMapper,
                                 JwtUtil jwtUtil) {
        this.vehicleInfoMapper = vehicleInfoMapper;
        this.vehicleStatusRecordMapper = vehicleStatusRecordMapper;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(value = "page_no", defaultValue = "0") Integer pageNo,
            @RequestParam(value = "project_no", required = false) String projectNo,
            @RequestParam(value = "order_no", required = false) String orderNo,
            @RequestParam(value = "model_code", required = false) Integer modelCode,
            @RequestParam(value = "status_code", required = false) Integer statusCode,
            @RequestParam(value = "color", required = false) String color,
            @RequestParam(value = "vin", required = false) String vin,
            @RequestParam(value = "token", required = false) String tokenParam,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }

        int safePageNo = pageNo == null || pageNo < 0 ? 0 : pageNo;
        int offset = safePageNo * PAGE_SIZE;

        Long total = vehicleInfoMapper.countByCondition(projectNo, orderNo, modelCode, statusCode, color, vin);
        List<VehicleInfo> rows = vehicleInfoMapper.selectPageByCondition(
                projectNo, orderNo, modelCode, statusCode, color, vin, offset, PAGE_SIZE
        );

        Map<String, Object> payload = new HashMap<>();
        payload.put("page_no", safePageNo);
        payload.put("page_size", PAGE_SIZE);
        payload.put("total", total);
        payload.put("records", rows);

        return new Result<>(0, "success", payload);
    }

    @PostMapping("/insert")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> insert(@RequestBody VehicleInfoModifyRequest request,
                               @RequestParam(value = "token", required = false) String tokenParam,
                               @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (!isRequiredFieldsValid(request)) {
            return new Result<>(2002, "数据类型错误", null);
        }
        VehicleInfo vehicleInfo = toVehicleInfo(request);
        try {
            int infoRows = vehicleInfoMapper.insert(vehicleInfo);

            VehicleStatusRecord statusRecord = new VehicleStatusRecord();
            statusRecord.setVehicleId(vehicleInfo.getVehicleId());
            statusRecord.setRecordTime(null);
            statusRecord.setStatusCode(request.getStatusCode());
            statusRecord.setRemark(request.getRemark());
            int statusRows = vehicleStatusRecordMapper.insert(statusRecord);

            if (infoRows > 0 && statusRows > 0) {
                return new Result<>(0, "success", null);
            }
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new Result<>(2002, "数据类型错误", null);
        } catch (DuplicateKeyException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new Result<>(2003, "主键重复", null);
        } catch (DataAccessException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new Result<>(2002, "数据类型错误", null);
        }
    }

    @PostMapping("/delete")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(@RequestBody List<Integer> vehicleIds,
                               @RequestParam(value = "token", required = false) String tokenParam,
                               @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (vehicleIds == null || vehicleIds.isEmpty() || vehicleIds.stream().anyMatch(id -> id == null)) {
            return new Result<>(2002, "数据类型错误", null);
        }

        Set<Integer> uniqueSet = new LinkedHashSet<>(vehicleIds);
        List<Integer> uniqueIds = new ArrayList<>(uniqueSet);

        Long existsCount = vehicleInfoMapper.countByVehicleIds(uniqueIds);
        if (existsCount == null || existsCount != uniqueIds.size()) {
            return new Result<>(2004, "vehicle_id不存在", null);
        }
        try {
            vehicleStatusRecordMapper.deleteByVehicleIds(uniqueIds);
            int deleted = vehicleInfoMapper.deleteByVehicleIds(uniqueIds);
            if (deleted != uniqueIds.size()) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return new Result<>(2004, "vehicle_id不存在", null);
            }
            return new Result<>(0, "success", null);
        } catch (DataAccessException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new Result<>(2002, "数据类型错误", null);
        }
    }

    @PostMapping("/modify")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> modify(@RequestBody VehicleInfoModifyRequest request,
                               @RequestParam(value = "token", required = false) String tokenParam,
                               @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (!isRequiredFieldsValid(request)) {
            return new Result<>(2002, "数据类型错误", null);
        }

        VehicleInfo existing = vehicleInfoMapper.selectById(request.getVehicleId());
        if (existing == null) {
            return new Result<>(2004, "vehicle_id不存在", null);
        }

        VehicleInfo vehicleInfo = toVehicleInfo(request);
        try {
            int infoRows = vehicleInfoMapper.updateById(vehicleInfo);

            VehicleStatusRecord statusRecord = new VehicleStatusRecord();
            statusRecord.setVehicleId(request.getVehicleId());
            statusRecord.setRecordTime(null);
            statusRecord.setStatusCode(request.getStatusCode());
            statusRecord.setRemark(request.getRemark());
            int statusRows = vehicleStatusRecordMapper.insert(statusRecord);

            if (infoRows > 0 && statusRows > 0) {
                return new Result<>(0, "success", null);
            }
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new Result<>(2004, "vehicle_id不存在", null);
        } catch (DataAccessException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new Result<>(2002, "数据类型错误", null);
        }
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleJsonTypeError() {
        return new Result<>(2002, "数据类型错误", null);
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

    private boolean isRequiredFieldsValid(VehicleInfoModifyRequest request) {
        return request != null
                && request.getVehicleId() != null
                && request.getModelCode() != null
                && hasText(request.getOrderNo())
                && hasText(request.getCabNo())
                && hasText(request.getFrontAxleNo())
                && hasText(request.getRearAxleNo())
                && request.getStatusCode() != null
                && hasText(request.getRemark());
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private VehicleInfo toVehicleInfo(VehicleInfoModifyRequest request) {
        VehicleInfo vehicleInfo = new VehicleInfo();
        vehicleInfo.setVehicleId(request.getVehicleId());
        vehicleInfo.setModelCode(request.getModelCode());
        vehicleInfo.setOrderNo(request.getOrderNo());
        vehicleInfo.setProjectNo(request.getProjectNo());
        vehicleInfo.setVin(request.getVin());
        vehicleInfo.setCabNo(request.getCabNo());
        vehicleInfo.setEngineNo(request.getEngineNo());
        vehicleInfo.setGearboxNo(request.getGearboxNo());
        vehicleInfo.setFrontAxleNo(request.getFrontAxleNo());
        vehicleInfo.setMiddleAxleNo(request.getMiddleAxleNo());
        vehicleInfo.setRearAxleNo(request.getRearAxleNo());
        vehicleInfo.setColor(request.getColor());
        vehicleInfo.setStatusCode(request.getStatusCode());
        return vehicleInfo;
    }
}

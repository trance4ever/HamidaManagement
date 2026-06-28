package com.qsl.controller;

import com.qsl.common.JwtUtil;
import com.qsl.common.Result;
import com.qsl.dto.VehicleFaultDetailInsertRequest;
import com.qsl.dto.VehicleFaultDetailModifyRequest;
import com.qsl.dto.VehicleFaultDetailOutputItem;
import com.qsl.dto.VehicleFaultDetailOutputRequest;
import com.qsl.entity.VehicleFaultDetail;
import com.qsl.entity.VehicleInfo;
import com.qsl.entity.VehicleStatusRecord;
import com.qsl.mapper.VehicleFaultDetailMapper;
import com.qsl.mapper.VehicleInfoMapper;
import com.qsl.mapper.VehicleStatusRecordMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/vehiclefaultdetail")
public class VehicleFaultDetailController {

    private final VehicleFaultDetailMapper vehicleFaultDetailMapper;
    private final VehicleInfoMapper vehicleInfoMapper;
    private final VehicleStatusRecordMapper vehicleStatusRecordMapper;
    private final JwtUtil jwtUtil;

    public VehicleFaultDetailController(VehicleFaultDetailMapper vehicleFaultDetailMapper,
                                        VehicleInfoMapper vehicleInfoMapper,
                                        VehicleStatusRecordMapper vehicleStatusRecordMapper,
                                        JwtUtil jwtUtil) {
        this.vehicleFaultDetailMapper = vehicleFaultDetailMapper;
        this.vehicleInfoMapper = vehicleInfoMapper;
        this.vehicleStatusRecordMapper = vehicleStatusRecordMapper;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/list")
    public Result<List<VehicleFaultDetail>> list(@RequestParam("vehicle_id") Integer vehicleId,
                                                 @RequestParam(value = "token", required = false) String tokenParam,
                                                 @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (vehicleId == null) {
            return new Result<>(2007, "数据格式错误", null);
        }

        VehicleInfo vehicleInfo = vehicleInfoMapper.selectById(vehicleId);
        if (vehicleInfo == null) {
            return new Result<>(2004, "vehicle_id不存在", null);
        }

        return new Result<>(0, "success", vehicleFaultDetailMapper.selectByVehicleId(vehicleId));
    }

    @PostMapping("/insert")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> insert(@RequestBody VehicleFaultDetailInsertRequest request,
                               @RequestParam(value = "token", required = false) String tokenParam,
                               @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (!isInsertValid(request)) {
            return new Result<>(2007, "数据格式错误", null);
        }

        VehicleInfo vehicleInfo = vehicleInfoMapper.selectById(request.getVehicleId());
        if (vehicleInfo == null) {
            return new Result<>(2004, "vehicle_id不存在", null);
        }

        VehicleFaultDetail entity = new VehicleFaultDetail();
        entity.setVehicleId(request.getVehicleId());
        entity.setFaultTime(null);
        entity.setFaultType(request.getFaultType());
        entity.setFaultPart(request.getFaultPart());
        entity.setPartName(request.getPartName());
        entity.setFaultDesc(request.getFaultDesc());
        entity.setFaultQty(request.getFaultQty());

        try {
            int rows = vehicleFaultDetailMapper.insert(entity);
            if (rows <= 0) {
                return new Result<>(2007, "数据格式错误", null);
            }

            if (vehicleInfo.getStatusCode() == null || vehicleInfo.getStatusCode() != 6) {
                vehicleInfoMapper.updateStatusCode(vehicleInfo.getVehicleId(), 6);
                VehicleStatusRecord statusRecord = new VehicleStatusRecord();
                statusRecord.setVehicleId(vehicleInfo.getVehicleId());
                statusRecord.setRecordTime(null);
                statusRecord.setStatusCode(6);
                statusRecord.setRemark("车辆出现故障");
                vehicleStatusRecordMapper.insert(statusRecord);
            }

            return new Result<>(0, "success", null);
        } catch (DataAccessException e) {
            return new Result<>(2007, "数据格式错误", null);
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
            return new Result<>(2007, "数据格式错误", null);
        }

        Set<Long> uniqueSet = new LinkedHashSet<>(recordIds);
        List<Long> uniqueIds = new ArrayList<>(uniqueSet);
        Long count = vehicleFaultDetailMapper.countByRecordIds(uniqueIds);
        if (count == null || count != uniqueIds.size()) {
            return new Result<>(2008, "record_id不存在", null);
        }

        List<Integer> affectedVehicleIds = vehicleFaultDetailMapper.selectVehicleIdsByRecordIds(uniqueIds);
        vehicleFaultDetailMapper.deleteByRecordIds(uniqueIds);
        recoverVehicleStatusIfNeeded(affectedVehicleIds);
        return new Result<>(0, "success", null);
    }

    @PostMapping("/modify")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> modify(@RequestBody VehicleFaultDetailModifyRequest request,
                               @RequestParam(value = "token", required = false) String tokenParam,
                               @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (!isModifyValid(request)) {
            return new Result<>(2007, "数据格式错误", null);
        }

        VehicleFaultDetail existing = vehicleFaultDetailMapper.selectByRecordId(request.getRecordId());
        if (existing == null) {
            return new Result<>(2008, "record_id不存在", null);
        }

        VehicleInfo targetVehicle = vehicleInfoMapper.selectById(request.getVehicleId());
        if (targetVehicle == null) {
            return new Result<>(2004, "vehicle_id不存在", null);
        }

        VehicleFaultDetail entity = new VehicleFaultDetail();
        entity.setRecordId(request.getRecordId());
        entity.setVehicleId(request.getVehicleId());
        entity.setFaultType(request.getFaultType());
        entity.setFaultPart(request.getFaultPart());
        entity.setPartName(request.getPartName());
        entity.setFaultDesc(request.getFaultDesc());
        entity.setFaultQty(request.getFaultQty());

        try {
            int rows = vehicleFaultDetailMapper.updateById(entity);
            if (rows <= 0) {
                return new Result<>(2007, "数据格式错误", null);
            }

            List<Integer> affectedVehicleIds = new ArrayList<>();
            affectedVehicleIds.add(existing.getVehicleId());
            if (!existing.getVehicleId().equals(request.getVehicleId())) {
                affectedVehicleIds.add(request.getVehicleId());
            }
            recoverVehicleStatusIfNeeded(affectedVehicleIds);
            return new Result<>(0, "success", null);
        } catch (DataAccessException e) {
            return new Result<>(2007, "数据格式错误", null);
        }
    }

    @PostMapping("/output")
    public Result<List<VehicleFaultDetailOutputItem>> output(@RequestBody VehicleFaultDetailOutputRequest request,
                                                             @RequestParam(value = "token", required = false) String tokenParam,
                                                             @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String token = extractToken(tokenParam, authorizationHeader);
        if (!jwtUtil.isValidToken(token)) {
            return new Result<>(2001, "jwt令牌无效", null);
        }
        if (request == null) {
            return new Result<>(2007, "数据格式错误", null);
        }

        List<Integer> vehicleIds = resolveOutputVehicleIds(request);
        if (vehicleIds == null) {
            return new Result<>(2007, "数据格式错误", null);
        }

        if (vehicleIds.isEmpty()) {
            return new Result<>(0, "success", new ArrayList<>());
        }
        List<VehicleFaultDetailOutputItem> items = vehicleFaultDetailMapper.selectMissingPartsByVehicleIds(vehicleIds);
        return new Result<>(0, "success", items);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleJsonTypeError() {
        return new Result<>(2007, "数据格式错误", null);
    }

    private List<Integer> resolveOutputVehicleIds(VehicleFaultDetailOutputRequest request) {
        List<Integer> requestVehicleIds = request.getVehicleIds();
        String projectNo = request.getProjectNo();
        String orderNo = request.getOrderNo();

        boolean hasVehicleIds = requestVehicleIds != null && !requestVehicleIds.isEmpty();
        boolean hasProjectNo = hasText(projectNo);
        boolean hasOrderNo = hasText(orderNo);

        if (hasVehicleIds) {
            List<Integer> safeVehicleIds = requestVehicleIds == null ? new ArrayList<>() : requestVehicleIds;
            if (safeVehicleIds.stream().anyMatch(id -> id == null)) {
                return null;
            }
            Set<Integer> uniqueSet = new LinkedHashSet<>(safeVehicleIds);
            List<Integer> uniqueIds = new ArrayList<>(uniqueSet);
            Long existingCount = vehicleInfoMapper.countByVehicleIds(uniqueIds);
            if (existingCount == null || existingCount != uniqueIds.size()) {
                throw new OutputValidationException(2004, "vehicle_id不存在");
            }
            return uniqueIds;
        }

        if (!hasProjectNo) {
            return null;
        }
        Long projectCount = vehicleInfoMapper.countByProjectNo(projectNo);
        if (projectCount == null || projectCount == 0) {
            throw new OutputValidationException(2009, "project_no不存在");
        }
        if (!hasOrderNo) {
            return vehicleInfoMapper.selectVehicleIdsByProjectNo(projectNo);
        }

        Long orderCount = vehicleInfoMapper.countByProjectNoAndOrderNo(projectNo, orderNo);
        if (orderCount == null || orderCount == 0) {
            throw new OutputValidationException(2010, "order_no不存在");
        }
        return vehicleInfoMapper.selectVehicleIdsByProjectNoAndOrderNo(projectNo, orderNo);
    }

    @ExceptionHandler(OutputValidationException.class)
    public Result<Void> handleOutputValidationException(OutputValidationException ex) {
        return new Result<>(ex.code, ex.getMessage(), null);
    }

    private void recoverVehicleStatusIfNeeded(List<Integer> vehicleIds) {
        if (vehicleIds == null || vehicleIds.isEmpty()) {
            return;
        }
        Set<Integer> uniqueSet = new LinkedHashSet<>(vehicleIds);
        for (Integer vehicleId : uniqueSet) {
            if (vehicleId == null) {
                continue;
            }
            Long openFaultCount = vehicleFaultDetailMapper.countOpenFaultByVehicleId(vehicleId);
            if (openFaultCount != null && openFaultCount > 0) {
                continue;
            }
            VehicleInfo vehicleInfo = vehicleInfoMapper.selectById(vehicleId);
            if (vehicleInfo == null) {
                continue;
            }
            int newStatus = hasText(vehicleInfo.getVin()) ? 3 : 7;
            vehicleInfoMapper.updateStatusCode(vehicleId, newStatus);
            VehicleStatusRecord statusRecord = new VehicleStatusRecord();
            statusRecord.setVehicleId(vehicleId);
            statusRecord.setRecordTime(null);
            statusRecord.setStatusCode(newStatus);
            statusRecord.setRemark("故障已全部修复");
            vehicleStatusRecordMapper.insert(statusRecord);
        }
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

    private boolean isInsertValid(VehicleFaultDetailInsertRequest request) {
        return request != null
                && request.getVehicleId() != null
                && request.getFaultType() != null
                && hasText(request.getFaultPart())
                && request.getFaultQty() != null;
    }

    private boolean isModifyValid(VehicleFaultDetailModifyRequest request) {
        return request != null
                && request.getRecordId() != null
                && request.getVehicleId() != null
                && request.getFaultType() != null
                && hasText(request.getFaultPart())
                && request.getFaultQty() != null;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static class OutputValidationException extends RuntimeException {
        private final int code;

        private OutputValidationException(int code, String message) {
            super(message);
            this.code = code;
        }
    }
}

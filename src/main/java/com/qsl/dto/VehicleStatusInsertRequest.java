package com.qsl.dto;

import lombok.Data;

@Data
public class VehicleStatusInsertRequest {
    private Integer vehicleId;
    private Integer statusCode;
    private String remark;
}

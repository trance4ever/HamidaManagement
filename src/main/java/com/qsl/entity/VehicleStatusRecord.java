package com.qsl.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VehicleStatusRecord {
    private Long recordId;
    private Integer vehicleId;
    private LocalDateTime recordTime;
    private Integer statusCode;
    private String remark;
}

package com.qsl.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VehicleFaultDetail {
    private Long recordId;
    private Integer vehicleId;
    private LocalDateTime faultTime;
    private Integer faultType;
    private String faultPart;
    private String partName;
    private String faultDesc;
    private Integer faultQty;
}

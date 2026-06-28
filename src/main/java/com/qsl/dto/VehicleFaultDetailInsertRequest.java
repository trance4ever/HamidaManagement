package com.qsl.dto;

import lombok.Data;

@Data
public class VehicleFaultDetailInsertRequest {
    private Integer vehicleId;
    private Integer faultType;
    private String faultPart;
    private String partName;
    private String faultDesc;
    private Integer faultQty;
}

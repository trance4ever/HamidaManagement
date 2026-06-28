package com.qsl.entity;

import lombok.Data;

@Data
public class VehicleInfo {
    private Integer vehicleId;
    private Integer modelCode;
    private String orderNo;
    private String projectNo;
    private String vin;
    private String cabNo;
    private String engineNo;
    private String gearboxNo;
    private String frontAxleNo;
    private String middleAxleNo;
    private String rearAxleNo;
    private String color;
    private Integer statusCode;
}

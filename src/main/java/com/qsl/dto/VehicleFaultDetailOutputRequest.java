package com.qsl.dto;

import lombok.Data;

import java.util.List;

@Data
public class VehicleFaultDetailOutputRequest {
    private List<Integer> vehicleIds;
    private String projectNo;
    private String orderNo;
}

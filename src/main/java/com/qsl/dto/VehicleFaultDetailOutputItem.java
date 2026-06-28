package com.qsl.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleFaultDetailOutputItem {
    private String faultPart;
    private String partName;
    private Long faultQty;
}

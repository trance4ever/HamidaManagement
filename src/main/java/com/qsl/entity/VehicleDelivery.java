package com.qsl.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class VehicleDelivery {
    private Integer vehicleNo;
    private String customerName;
    private String customerPhone;
    private LocalDate deliveryDate;
    private String photoCode;
}

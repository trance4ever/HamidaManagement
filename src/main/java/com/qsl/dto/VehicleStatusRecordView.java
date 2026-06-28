package com.qsl.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class VehicleStatusRecordView {
    private LocalDateTime recordTime;
    private Integer statusCode;
    private String remark;
}

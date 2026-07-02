package com.qsl.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class IncomingPartDetail {
    private Integer recordId;
    private String projectNo;
    private String drawingNo;
    private String partName;
    private Integer quantity;
    private LocalDateTime createTime;
    private Integer isUsed;
}

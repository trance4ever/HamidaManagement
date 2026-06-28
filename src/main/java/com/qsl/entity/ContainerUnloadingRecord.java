package com.qsl.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ContainerUnloadingRecord {
    private Integer recordId;
    private String containerNo;
    private LocalDateTime recordTime;
    private Integer photoType;
    private String photoCode;
}

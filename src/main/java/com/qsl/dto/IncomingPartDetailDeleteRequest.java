package com.qsl.dto;

import lombok.Data;

import java.util.List;

@Data
public class IncomingPartDetailDeleteRequest {
    private List<String> projectNos;
    private List<Integer> recordIds;
}

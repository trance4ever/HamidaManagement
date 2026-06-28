package com.qsl.mapper;

import com.qsl.entity.AttendanceRecord;

import java.util.List;

public interface AttendanceRecordMapper {
    int insert(AttendanceRecord entity);

    AttendanceRecord selectById(Integer recordId);

    List<AttendanceRecord> selectAll();

    int updateById(AttendanceRecord entity);

    int deleteById(Integer recordId);
}

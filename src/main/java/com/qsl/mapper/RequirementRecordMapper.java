package com.qsl.mapper;

import com.qsl.entity.RequirementRecord;

import java.util.List;

public interface RequirementRecordMapper {
    int insert(RequirementRecord entity);

    RequirementRecord selectById(Long recordId);

    List<RequirementRecord> selectAll();

    int updateById(RequirementRecord entity);

    int deleteById(Long recordId);
}

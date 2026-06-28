package com.qsl.mapper;

import com.qsl.entity.ContainerUnloadingRecord;

import java.util.List;

public interface ContainerUnloadingRecordMapper {
    int insert(ContainerUnloadingRecord entity);

    ContainerUnloadingRecord selectById(Integer recordId);

    List<ContainerUnloadingRecord> selectAll();

    int updateById(ContainerUnloadingRecord entity);

    int deleteById(Integer recordId);
}

package com.qsl.mapper;

import com.qsl.entity.OverseasPersonnelInfo;

import java.util.List;

public interface OverseasPersonnelInfoMapper {
    int insert(OverseasPersonnelInfo entity);

    OverseasPersonnelInfo selectById(Integer recordId);

    List<OverseasPersonnelInfo> selectAll();

    int updateById(OverseasPersonnelInfo entity);

    int deleteById(Integer recordId);
}

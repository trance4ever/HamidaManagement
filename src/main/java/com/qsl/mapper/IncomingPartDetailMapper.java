package com.qsl.mapper;

import com.qsl.entity.IncomingPartDetail;

import java.util.List;

public interface IncomingPartDetailMapper {
    int insert(IncomingPartDetail entity);

    IncomingPartDetail selectById(Integer recordId);

    List<IncomingPartDetail> selectAll();

    int updateById(IncomingPartDetail entity);

    int deleteById(Integer recordId);
}

package com.qsl.mapper;

import com.qsl.entity.PersonnelDetail;

import java.util.List;

public interface PersonnelDetailMapper {
    int insert(PersonnelDetail entity);

    PersonnelDetail selectById(Integer recordId);

    List<PersonnelDetail> selectAll();

    int updateById(PersonnelDetail entity);

    int deleteById(Integer recordId);
}

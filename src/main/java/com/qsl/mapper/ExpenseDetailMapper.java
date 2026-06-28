package com.qsl.mapper;

import com.qsl.entity.ExpenseDetail;

import java.util.List;

public interface ExpenseDetailMapper {
    int insert(ExpenseDetail entity);

    ExpenseDetail selectById(Long recordId);

    List<ExpenseDetail> selectAll();

    int updateById(ExpenseDetail entity);

    int deleteById(Long recordId);
}

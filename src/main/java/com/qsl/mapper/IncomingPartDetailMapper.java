package com.qsl.mapper;

import com.qsl.entity.IncomingPartDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface IncomingPartDetailMapper {
    int insert(IncomingPartDetail entity);

    IncomingPartDetail selectById(Integer recordId);

    List<IncomingPartDetail> selectAll();

    Long countByCondition(@Param("projectNo") String projectNo,
                          @Param("drawingNo") String drawingNo,
                          @Param("isUsed") Integer isUsed);

    List<IncomingPartDetail> selectPageByCondition(@Param("projectNo") String projectNo,
                                                   @Param("drawingNo") String drawingNo,
                                                   @Param("isUsed") Integer isUsed,
                                                   @Param("offset") Integer offset,
                                                   @Param("limit") Integer limit);

    Long countByProjectNos(@Param("projectNos") List<String> projectNos);

    Long countByRecordIds(@Param("recordIds") List<Integer> recordIds);

    int deleteByProjectNos(@Param("projectNos") List<String> projectNos);

    int deleteByRecordIds(@Param("recordIds") List<Integer> recordIds);

    int updateById(IncomingPartDetail entity);

    int deleteById(Integer recordId);
}

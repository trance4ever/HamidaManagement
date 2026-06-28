package com.qsl.mapper;

import com.qsl.entity.VehicleInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface VehicleInfoMapper {
    int insert(VehicleInfo entity);

    VehicleInfo selectById(Integer vehicleId);

    List<VehicleInfo> selectAll();

    Long countByCondition(@Param("projectNo") String projectNo,
                          @Param("orderNo") String orderNo,
                          @Param("modelCode") Integer modelCode,
                          @Param("statusCode") Integer statusCode,
                          @Param("color") String color,
                          @Param("vin") String vin);

    List<VehicleInfo> selectPageByCondition(@Param("projectNo") String projectNo,
                                            @Param("orderNo") String orderNo,
                                            @Param("modelCode") Integer modelCode,
                                            @Param("statusCode") Integer statusCode,
                                            @Param("color") String color,
                                            @Param("vin") String vin,
                                            @Param("offset") Integer offset,
                                            @Param("limit") Integer limit);

    Long countByVehicleIds(@Param("vehicleIds") List<Integer> vehicleIds);

    Long countByProjectNo(@Param("projectNo") String projectNo);

    Long countByProjectNoAndOrderNo(@Param("projectNo") String projectNo, @Param("orderNo") String orderNo);

    List<Integer> selectVehicleIdsByProjectNo(@Param("projectNo") String projectNo);

    List<Integer> selectVehicleIdsByProjectNoAndOrderNo(@Param("projectNo") String projectNo, @Param("orderNo") String orderNo);

    int updateStatusCode(@Param("vehicleId") Integer vehicleId, @Param("statusCode") Integer statusCode);

    int deleteByVehicleIds(@Param("vehicleIds") List<Integer> vehicleIds);

    int updateById(VehicleInfo entity);

    int deleteById(Integer vehicleId);
}

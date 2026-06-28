package com.qsl.mapper;

import com.qsl.entity.VehicleStatusRecord;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VehicleStatusRecordMapper {
    int insert(VehicleStatusRecord entity);

    VehicleStatusRecord selectById(@Param("vehicleId") Integer vehicleId, @Param("recordTime") LocalDateTime recordTime);

    List<VehicleStatusRecord> selectAll();

    List<VehicleStatusRecord> selectByVehicleId(@Param("vehicleId") Integer vehicleId);

    int updateById(VehicleStatusRecord entity);

    Long countByRecordIds(@Param("recordIds") List<Long> recordIds);

    int deleteByRecordIds(@Param("recordIds") List<Long> recordIds);

    int deleteByVehicleIds(@Param("vehicleIds") List<Integer> vehicleIds);

    int deleteById(@Param("vehicleId") Integer vehicleId, @Param("recordTime") LocalDateTime recordTime);
}

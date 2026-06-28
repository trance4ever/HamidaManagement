package com.qsl.mapper;

import com.qsl.dto.VehicleFaultDetailOutputItem;
import com.qsl.entity.VehicleFaultDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface VehicleFaultDetailMapper {
    int insert(VehicleFaultDetail entity);

    VehicleFaultDetail selectByRecordId(@Param("recordId") Long recordId);

    List<VehicleFaultDetail> selectByVehicleId(@Param("vehicleId") Integer vehicleId);

    int updateById(VehicleFaultDetail entity);

    Long countByRecordIds(@Param("recordIds") List<Long> recordIds);

    int deleteByRecordIds(@Param("recordIds") List<Long> recordIds);

    List<Integer> selectVehicleIdsByRecordIds(@Param("recordIds") List<Long> recordIds);

    Long countOpenFaultByVehicleId(@Param("vehicleId") Integer vehicleId);

    List<VehicleFaultDetailOutputItem> selectMissingPartsByVehicleIds(@Param("vehicleIds") List<Integer> vehicleIds);
}

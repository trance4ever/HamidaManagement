package com.qsl.mapper;

import com.qsl.entity.VehicleDelivery;

import java.util.List;

public interface VehicleDeliveryMapper {
    int insert(VehicleDelivery entity);

    VehicleDelivery selectById(Integer vehicleNo);

    List<VehicleDelivery> selectAll();

    int updateById(VehicleDelivery entity);

    int deleteById(Integer vehicleNo);
}

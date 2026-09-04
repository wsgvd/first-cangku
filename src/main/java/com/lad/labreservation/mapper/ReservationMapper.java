package com.lad.labreservation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lad.labreservation.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {
}